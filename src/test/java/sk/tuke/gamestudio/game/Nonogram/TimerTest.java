package sk.tuke.gamestudio.game.Nonogram;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sk.tuke.gamestudio.game.nonogram.core.Timer;

import static org.junit.jupiter.api.Assertions.*;

class TimerTest {
    private Timer timer;

    @BeforeEach
    void setUp() {
        timer = new Timer(60);
    }

    @Test
    void testTimerInitialization() {
        assertEquals("01:00", timer.getFormattedTime());
        assertFalse(timer.isExpired());
    }

    @Test
    void testTimerTick() {
        timer.tick();
        assertEquals("00:59", timer.getFormattedTime());
    }

    @Test
    void testMultipleTicks() {
        for (int i = 0; i < 10; i++) {
            timer.tick();
        }
        assertEquals("00:50", timer.getFormattedTime());
    }

    @Test
    void testTimerExpired() {
        for (int i = 0; i < 60; i++) {
            timer.tick();
        }
        assertTrue(timer.isExpired());
    }

    @Test
    void testTimerNotExpiredBefore() {
        for (int i = 0; i < 59; i++) {
            timer.tick();
        }
        assertFalse(timer.isExpired());
    }

    @Test
    void testGetFormattedTimeMinutes() {
        assertEquals("01:00", timer.getFormattedTime());

        timer.tick();
        assertEquals("00:59", timer.getFormattedTime());
    }

    @Test
    void testGetFormattedTimeSeconds() {
        Timer shortTimer = new Timer(5);
        assertEquals("00:05", shortTimer.getFormattedTime());

        shortTimer.tick();
        assertEquals("00:04", shortTimer.getFormattedTime());
    }

    @Test
    void testTimerReset() {
        for (int i = 0; i < 30; i++) {
            timer.tick();
        }
        assertEquals("00:30", timer.getFormattedTime());

        timer.reset();
        assertEquals("01:00", timer.getFormattedTime());
        assertFalse(timer.isExpired());
    }

    @Test
    void testTimerResetAfterExpired() {
        for (int i = 0; i < 60; i++) {
            timer.tick();
        }
        assertTrue(timer.isExpired());

        timer.reset();
        assertFalse(timer.isExpired());
        assertEquals("01:00", timer.getFormattedTime());
    }

    @Test
    void testTimerZero() {
        Timer zeroTimer = new Timer(0);
        assertTrue(zeroTimer.isExpired());
        assertEquals("00:00", zeroTimer.getFormattedTime());
    }

    @Test
    void testTimerOneSecond() {
        Timer oneSecTimer = new Timer(1);
        assertEquals("00:01", oneSecTimer.getFormattedTime());
        assertFalse(oneSecTimer.isExpired());

        oneSecTimer.tick();
        assertTrue(oneSecTimer.isExpired());
        assertEquals("00:00", oneSecTimer.getFormattedTime());
    }

    @Test
    void testTimerLargeValue() {
        Timer largeTimer = new Timer(3661); // 1 hour, 1 minute, 1 second
        assertEquals("61:01", largeTimer.getFormattedTime()); // 61 minutes, 1 second

        for (int i = 0; i < 3661; i++) {
            largeTimer.tick();
        }
        assertTrue(largeTimer.isExpired());
    }

    @Test
    void testTimerFormattingPadding() {
        Timer timer2 = new Timer(65); // 1 minute, 5 seconds
        assertEquals("01:05", timer2.getFormattedTime());

        timer2.tick();
        assertEquals("01:04", timer2.getFormattedTime());
    }

    @Test
    void testTimerTick300Seconds() {
        Timer fiveMinTimer = new Timer(300);
        assertEquals("05:00", fiveMinTimer.getFormattedTime());

        for (int i = 0; i < 150; i++) {
            fiveMinTimer.tick();
        }
        assertEquals("02:30", fiveMinTimer.getFormattedTime());
    }

    @Test
    void testTimerIsExpiredNegative() {
        Timer timer2 = new Timer(1);
        timer2.tick();
        timer2.tick(); // Go below 0
        assertTrue(timer2.isExpired());
    }
}
