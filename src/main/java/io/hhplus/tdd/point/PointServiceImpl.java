package io.hhplus.tdd.point;

import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PointServiceImpl implements PointService {

    private static final long MAX_BALANCE = 2_000_000L;

    // 유저 포인트 저장소 (임시 메모리)
    private final Map<Long, UserPoint> accounts = new ConcurrentHashMap<>();

    // 유저별 포인트 내역 저장소
    private final Map<Long, Deque<PointHistory>> histories = new ConcurrentHashMap<>();

    @Override
    public UserPoint getPoint(long userId) {
        return accounts.computeIfAbsent(userId, id -> new UserPoint(id, 0L, System.currentTimeMillis()));
    }

    @Override
    public List<PointHistory> getHistories(long userId) {
        var dq = histories.getOrDefault(userId, new ArrayDeque<>());
        return dq.stream().toList();
    }

    @Override
    public UserPoint charge(long userId, long amount) {
        if (amount <= 0) throw new IllegalArgumentException("충전 금액은 0보다 커야 합니다.");

        UserPoint before = getPoint(userId);
        long newBalance = before.point() + amount;

        if (newBalance > MAX_BALANCE)
            throw new IllegalStateException("최대 잔고를 초과합니다.");

        UserPoint after = new UserPoint(userId, newBalance, System.currentTimeMillis());
        accounts.put(userId, after);

        PointHistory history = new PointHistory(
                0L, userId, amount, TransactionType.CHARGE, Instant.now().toEpochMilli()
        );
        histories.computeIfAbsent(userId, k -> new ArrayDeque<>()).addFirst(history);

        return after;
    }

    @Override
    public UserPoint use(long userId, long amount) {
        if (amount <= 0) throw new IllegalArgumentException("사용 금액은 0보다 커야 합니다.");

        UserPoint before = getPoint(userId);
        if (before.point() < amount)
            throw new IllegalStateException("잔고 부족입니다.");

        UserPoint after = new UserPoint(userId, before.point() - amount, System.currentTimeMillis());
        accounts.put(userId, after);

        PointHistory history = new PointHistory(
                0L, userId, -amount, TransactionType.USE, Instant.now().toEpochMilli()
        );
        histories.computeIfAbsent(userId, k -> new ArrayDeque<>()).addFirst(history);

        return after;
    }
}