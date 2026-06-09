package com.calculator.servlet;

import com.calculator.model.CalculatorOperation;
import com.calculator.service.PluginManager;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.*;
import java.util.Map;

@WebServlet(urlPatterns = {"/api/plugins"})
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 10 * 1024 * 1024,
    maxRequestSize = 10 * 1024 * 1024
)
public class PluginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        PluginManager pm = PluginManager.getInstance();
        JsonObject json = new JsonObject();

        if (pm == null) {
            json.addProperty("error", "Plugin manager not initialized");
            out.print(json.toString());
            return;
        }

        Map<String, CalculatorOperation> imported = pm.getImportedPlugins();
        JsonArray importedArray = new JsonArray();
        for (Map.Entry<String, CalculatorOperation> entry : imported.entrySet()) {
            JsonObject pluginInfo = new JsonObject();
            pluginInfo.addProperty("name", entry.getKey());
            pluginInfo.addProperty("symbol", entry.getValue().getSymbol());
            pluginInfo.addProperty("displayName", entry.getValue().getName());
            importedArray.add(pluginInfo);
        }
        json.add("imported", importedArray);

        out.print(json.toString());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        JsonObject json = new JsonObject();

        PluginManager pm = PluginManager.getInstance();
        if (pm == null) {
            json.addProperty("error", "Plugin manager not initialized");
            out.print(json.toString());
            return;
        }

        try {
            Part filePart = request.getPart("pluginFile");
            if (filePart == null) {
                json.addProperty("error", "No file uploaded");
                out.print(json.toString());
                return;
            }

            String fileName = getFileName(filePart);
            if (fileName == null || !fileName.endsWith(".jar")) {
                json.addProperty("error", "Please select a .jar file");
                out.print(json.toString());
                return;
            }

            String pluginsDir = pm.getPluginsDirectory();
            File targetFile = new File(pluginsDir, fileName);

            try (InputStream input = filePart.getInputStream();
                 FileOutputStream fos = new FileOutputStream(targetFile)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = input.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }
            }

            String pluginName = fileName.replace(".jar", "");
            boolean success = pm.importPlugin(pluginName);

            json.addProperty("success", success);
            if (success) {
                CalculatorOperation op = pm.getImportedPlugins().get(pluginName);
                if (op != null) {
                    json.addProperty("symbol", op.getSymbol());
                    json.addProperty("displayName", op.getName());
                    json.addProperty("name", pluginName);
                }
            } else {
                json.addProperty("error", "Failed to load plugin from JAR");
                targetFile.delete();
            }

        } catch (Exception e) {
            json.addProperty("error", "Upload error: " + e.getMessage());
        }

        out.print(json.toString());
    }

    private String getFileName(Part part) {
        String header = part.getHeader("content-disposition");
        if (header == null) return null;
        for (String token : header.split(";")) {
            if (token.trim().startsWith("filename")) {
                String name = token.substring(token.indexOf('=') + 1).trim().replace("\"", "");
                int lastSep = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
                if (lastSep >= 0) name = name.substring(lastSep + 1);
                return name;
            }
        }
        return null;
    }
}
