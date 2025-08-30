package app;


import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.*;

@WebServlet("/orders/*")
public class OrderServlet extends HttpServlet {
    private final Map<Integer, Order> orders = new HashMap<>();
    private final ObjectMapper mapper = new ObjectMapper();
    private int idCounter = 1;


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Order order = mapper.readValue(req.getInputStream(), Order.class);
        order.setId(idCounter++);
        orders.put(order.getId(), order);

        resp.setContentType("application/json");
        mapper.writeValue(resp.getOutputStream(), order);
    }


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        resp.setContentType("application/json");

        if (pathInfo == null || pathInfo.equals("/")) {

            mapper.writeValue(resp.getOutputStream(), orders.values());
        } else {
            int id = Integer.parseInt(pathInfo.substring(1));
            Order order = orders.get(id);
            if (order != null) {
                mapper.writeValue(resp.getOutputStream(), order);
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"error\":\"Order not found\"}");
            }
        }
    }


    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        int id = Integer.parseInt(pathInfo.substring(1));
        Order updatedOrder = mapper.readValue(req.getInputStream(), Order.class);

        if (orders.containsKey(id)) {
            updatedOrder.setId(id);
            orders.put(id, updatedOrder);
            resp.setContentType("application/json");
            mapper.writeValue(resp.getOutputStream(), updatedOrder);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }


    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        int id = Integer.parseInt(pathInfo.substring(1));
        Order removed = orders.remove(id);
        if (removed != null) {
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
