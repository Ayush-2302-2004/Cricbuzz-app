package com.krikbuzz.config;
import com.krikbuzz.websocket.MatchSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;

@Configuration @EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    private final MatchSocketHandler h;

    public WebSocketConfig(MatchSocketHandler h) {
        this.h = h;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry r) {
        r.addHandler(h, "/ws")
         .setAllowedOrigins(
             "http://localhost:5174",
             "http://localhost:5173"
         );
    }
}
