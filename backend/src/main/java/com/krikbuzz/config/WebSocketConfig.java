package com.krikbuzz.config;
import com.krikbuzz.websocket.MatchSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;
@Configuration @EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
 private final MatchSocketHandler h;
 public WebSocketConfig(MatchSocketHandler h){this.h=h;}
 public void registerWebSocketHandlers(WebSocketHandlerRegistry r){ r.addHandler(h,"/ws"); }
}
