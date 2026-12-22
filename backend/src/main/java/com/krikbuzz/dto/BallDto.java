package com.krikbuzz.dto;
import com.krikbuzz.entity.Ball;
public record BallDto(String type,long seq,int innings,int over,int ball,boolean legal,int runs,String extra,boolean wicket,String commentary){
 public static BallDto of(Ball b){ return new BallDto("ball",b.seq,b.innings,b.overNo,b.ballInOver,b.legal,b.runs,b.extra,b.wicket,b.commentary); }
}
