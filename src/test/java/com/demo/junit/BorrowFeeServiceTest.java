package com.demo.junit;

import com.demo.repository.DataStore;
import com.demo.service.BorrowFeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class BorrowFeeServiceTest {

    private BorrowFeeService feeService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        feeService = new BorrowFeeService();
    }

    @ParameterizedTest
    @CsvSource({
        "10000, 1, , 10000",
        "10000, 6, , 60000",
        "10000, 7, , 66500",
        "10000, 13, , 123500",
        "10000, 14, , 126000",
        "10000, 29, , 261000",
        "10000, 30, , 255000"
    })
    void calculateFeeDurationDiscountBoundaries(double rate, int days, String memberCode, double expected) {
        assertEquals(expected, feeService.calculateFee(rate, days, memberCode), 0.01);
    }

    @Test
    void calculateFeeStudent10ThresholdAndCap() {
        assertEquals(50000.0, feeService.calculateFee(10000, 5, "STUDENT10"), 0.01);
        assertEquals(470000.0, feeService.calculateFee(100000, 5, "student10"), 0.01);
    }

    @Test
    void calculateFeeVip20ThresholdAndCap() {
        assertEquals(320000.0, feeService.calculateFee(200000, 2, "VIP20"), 0.01);
        assertEquals(920000.0, feeService.calculateFee(500000, 2, "vip20"), 0.01);
    }

    @Test
    void calculateFeeInvalidInputsThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> feeService.calculateFee(0, 5, null));
        assertThrows(IllegalArgumentException.class, () -> feeService.calculateFee(1000001, 5, null));
        assertThrows(IllegalArgumentException.class, () -> feeService.calculateFee(10000, 0, null));
        assertThrows(IllegalArgumentException.class, () -> feeService.calculateFee(10000, 366, null));
        assertThrows(IllegalArgumentException.class, () -> feeService.calculateFee(50000, 5, "UNKNOWN"));
    }
}