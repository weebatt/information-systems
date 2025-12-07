package org.example.controller;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/docs")
public class DocsResource {
    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response swaggerUi(@Context UriInfo uriInfo) {
        String specUrl = uriInfo.getBaseUriBuilder().path("openapi").build().toString();
        String html = "<!DOCTYPE html>\n" +
                "<html lang=\"en\">\n" +
                "<head>\n" +
                "  <meta charset=\"UTF-8\"/>\n" +
                "  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1\"/>\n" +
                "  <title>API Docs</title>\n" +
                "  <link rel=\"stylesheet\" href=\"https://unpkg.com/swagger-ui-dist@5/swagger-ui.css\"/>\n" +
                "  <style> body { margin:0; background:#fafafa; } </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "  <div id=\"swagger-ui\"></div>\n" +
                "  <script src=\"https://unpkg.com/swagger-ui-dist@5/swagger-ui-bundle.js\" crossorigin></script>\n" +
                "  <script>\n" +
                "    window.ui = SwaggerUIBundle({\n" +
                "      url: '" + specUrl + "',\n" +
                "      dom_id: '#swagger-ui',\n" +
                "      deepLinking: true,\n" +
                "      presets: [SwaggerUIBundle.presets.apis],\n" +
                "    });\n" +
                "  </script>\n" +
                "</body>\n" +
                "</html>\n";
        return Response.ok(html).type(MediaType.TEXT_HTML).build();
    }
}
