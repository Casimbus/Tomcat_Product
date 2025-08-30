package app;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServletTest {

    private OrderServlet servlet;
    private ObjectMapper mapper;

    @BeforeEach
    void setUp() {
        servlet = new OrderServlet();
        mapper = new ObjectMapper();
    }

    @Test
    void testCreateOrder() throws Exception {

        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);

        String json = """
                {
                  "date": "2025-08-30",
                  "cost": 200.0,
                  "products": [
                    {"id":1, "name":"Apple", "cost":2.5}
                  ]
                }
                """;

        when(req.getInputStream()).thenReturn(new DelegatingServletInputStream(json));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        when(resp.getOutputStream()).thenReturn(new DelegatingServletOutputStream(out));

        servlet.doPost(req, resp);

        String result = out.toString();
        assertTrue(result.contains("\"id\""));
        verify(resp).setContentType("application/json");
    }

    @Test
    void testGetEmptyOrders() throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);

        when(req.getPathInfo()).thenReturn(null);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        when(resp.getOutputStream()).thenReturn(new DelegatingServletOutputStream(out));

        servlet.doGet(req, resp);

        assertEquals("[]", out.toString().trim());
    }

    @Test
    void testDeleteNonExistingOrder() throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);

        when(req.getPathInfo()).thenReturn("/99");

        servlet.doDelete(req, resp);

        verify(resp).setStatus(HttpServletResponse.SC_NOT_FOUND);
    }


    static class DelegatingServletInputStream extends ServletInputStream {
        private final ByteArrayInputStream bais;

        public DelegatingServletInputStream(String data) {
            this.bais = new ByteArrayInputStream(data.getBytes());
        }

        @Override
        public boolean isFinished() {
            return bais.available() == 0;
        }

        @Override
        public boolean isReady() {
            return true;
        }

        @Override
        public void setReadListener(ReadListener readListener) { }

        @Override
        public int read() {
            return bais.read();
        }
    }

    static class DelegatingServletOutputStream extends ServletOutputStream {
        private final OutputStream targetStream;

        public DelegatingServletOutputStream(OutputStream targetStream) {
            this.targetStream = targetStream;
        }

        @Override
        public void write(int b) throws IOException {
            targetStream.write(b);
        }

        @Override
        public boolean isReady() { return true; }

        @Override
        public void setWriteListener(WriteListener writeListener) { }
    }
}
