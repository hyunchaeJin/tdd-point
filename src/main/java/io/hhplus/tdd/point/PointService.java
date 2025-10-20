package io.hhplus.tdd.point;

import java.util.List;

public interface PointService {
    UserPoint getPoint(long userId);               // 포인트 조회
    List<PointHistory> getHistories(long userId);  // 내역 조회
    UserPoint charge(long userId, long amount);    // 충전
    UserPoint use(long userId, long amount);       // 사용
}