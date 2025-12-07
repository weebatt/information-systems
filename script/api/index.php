<?php
ini_set('display_errors', 1);
error_reporting(E_ALL);

header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, PATCH, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type, Authorization, X-Requested-With');

if ($_SERVER['REQUEST_METHOD'] == 'OPTIONS') {
    http_response_code(200);
    exit();
}

$apiBase = "http://localhost:25001/server-0.1.0";

$uri = $_SERVER['REQUEST_URI'];
$prefix = '/~s408116/api';
$path = preg_replace('#^' . preg_quote($prefix) . '#', '', $uri);
if ($path === '') $path = '/api';
$url = $apiBase . $path;

$options = [
    'http' => [
        'method' => $_SERVER['REQUEST_METHOD'],
        'header' => '',
        'ignore_errors' => true,
        'timeout' => 30
    ]
];

$input = file_get_contents('php://input');
if (in_array($_SERVER['REQUEST_METHOD'], ['POST', 'PUT', 'PATCH', 'DELETE'])) {
    if (!empty($input)) {
        $options['http']['content'] = $input;
    }
}

$headers = [];
foreach (getallheaders() as $key => $value) {
    $lowerKey = strtolower($key);
    if (!in_array($lowerKey, ['host', 'content-length'])) {
        $headers[] = "$key: $value";
    }
}

if (!empty($input) && !empty($headers)) {
    $hasContentType = false;
    foreach ($headers as $header) {
        if (stripos($header, 'Content-Type:') === 0) {
            $hasContentType = true;
            break;
        }
    }
    if (!$hasContentType) {
        $headers[] = 'Content-Type: application/json';
    }
}

if (!empty($headers)) {
    $options['http']['header'] = implode("\r\n", $headers);
}

error_log("Proxying: " . $_SERVER['REQUEST_METHOD'] . " " . $url);

try {
    $response = file_get_contents($url, false, stream_context_create($options));
    
    $http_response_header = $http_response_header ?? [];
    $code = 200;
    
    if (isset($http_response_header[0]) && preg_match('#HTTP/\d+\.\d+\s+(\d+)#', $http_response_header[0], $matches)) {
        $code = intval($matches[1]);
    }
    
    foreach ($http_response_header as $h) {
        $lowerH = strtolower($h);
        if (strpos($lowerH, 'transfer-encoding:') === 0 || 
            strpos($lowerH, 'connection:') === 0) {
            continue;
        }
        header($h);
    }
    
    http_response_code($code);
    echo $response;
    
} catch (Exception $e) {
    http_response_code(500);
    header('Content-Type: application/json');
    echo json_encode(['error' => 'Proxy error: ' . $e->getMessage()]);
}
