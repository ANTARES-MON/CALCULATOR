package com.calculator.servlet;

import com.calculator.service.PluginManager;
import com.google.gson.JsonObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/calculate")
public class CalculatorServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        JsonObject json = new JsonObject();

        try {
            String operation = request.getParameter("operation");
            String operand1Str = request.getParameter("operand1");
            String operand2Str = request.getParameter("operand2");

            if (operation == null || operand1Str == null) {
                json.addProperty("error", "Missing parameters");
                out.print(json.toString());
                return;
            }

            double operand1 = Double.parseDouble(operand1Str);
            double result;

            switch (operation) {
                case "+":
                    result = operand1 + Double.parseDouble(operand2Str);
                    break;
                case "-":
                    result = operand1 - Double.parseDouble(operand2Str);
                    break;
                case "*":
                    result = operand1 * Double.parseDouble(operand2Str);
                    break;
                case "/":
                    double divisor = Double.parseDouble(operand2Str);
                    if (divisor == 0) {
                        json.addProperty("error", "Division by zero");
                        out.print(json.toString());
                        return;
                    }
                    result = operand1 / divisor;
                    break;
                default:
                    PluginManager pm = PluginManager.getInstance();
                    if (pm != null) {
                        Double pluginResult = pm.executePlugin(operation, operand1);
                        if (pluginResult != null) {
                            result = pluginResult;
                            break;
                        }
                    }
                    json.addProperty("error", "Unknown operation: " + operation);
                    out.print(json.toString());
                    return;
            }

            double rounded = Math.round(result * 1e10) / 1e10;

            if (rounded == (long) rounded) {
                json.addProperty("result", String.valueOf((long) rounded));
            } else {
                json.addProperty("result", String.valueOf(rounded));
            }

        } catch (NumberFormatException e) {
            json.addProperty("error", "Invalid number format");
        } catch (Exception e) {
            json.addProperty("error", "Calculation error: " + e.getMessage());
        }

        out.print(json.toString());
    }
}
