package com.calculator.servlet;

import com.calculator.service.PluginManager;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.io.File;

@WebListener
public class AppInitializer implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        String pluginsPath = null;

        pluginsPath = System.getProperty("plugins.directory");

        if (pluginsPath == null || !new File(pluginsPath).exists()) {
            String webAppPath = sce.getServletContext().getRealPath("/");
            if (webAppPath != null) {
                File parent = new File(webAppPath).getParentFile();
                while (parent != null) {
                    File candidate = new File(parent, "plugins");
                    if (candidate.exists() && candidate.isDirectory()) {
                        pluginsPath = candidate.getAbsolutePath();
                        break;
                    }
                    parent = parent.getParentFile();
                }
            }
        }

        if (pluginsPath == null || !new File(pluginsPath).exists()) {
            String userHome = System.getProperty("user.home");
            String[] candidates = {
                    userHome + "/Downloads/plugins",
                    userHome + "/Desktop/plugins",
                    System.getProperty("user.dir") + "/../plugins",
                    System.getProperty("catalina.base") + "/../plugins"
            };
            for (String candidate : candidates) {
                File f = new File(candidate);
                if (f.exists() && f.isDirectory()) {
                    pluginsPath = f.getAbsolutePath();
                    break;
                }
            }
        }

        if (pluginsPath == null) {
            pluginsPath = System.getProperty("user.dir") + "/../plugins";
        }

        PluginManager.getInstance(pluginsPath);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
    }
}
