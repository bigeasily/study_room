package cn.study_room.controller;

import cn.study_room.dto.request.BookingRequest;
import cn.study_room.dto.request.SignInRequest;
import cn.study_room.dto.response.ApiResult;
import cn.study_room.dto.response.BookingResponse;
import cn.study_room.security.JwtUserDetails;
import cn.study_room.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public ApiResult<List<BookingResponse>> getMyBookings(@AuthenticationPrincipal JwtUserDetails userDetails) {
        return ApiResult.success(bookingService.getMyBookings(userDetails.getUserId()));
    }

    @PostMapping
    public ApiResult<BookingResponse> createBooking(@AuthenticationPrincipal JwtUserDetails userDetails,
                                                    @Valid @RequestBody BookingRequest request) {
        return ApiResult.success(bookingService.createBooking(userDetails.getUserId(), request));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> cancelBooking(@AuthenticationPrincipal JwtUserDetails userDetails,
                                         @PathVariable Long id) {
        bookingService.cancelBooking(id, userDetails.getUserId());
        return ApiResult.success();
    }

    @PostMapping("/sign")
    public ApiResult<Void> signIn(@AuthenticationPrincipal JwtUserDetails userDetails,
                                  @Valid @RequestBody SignInRequest request) {
        bookingService.signIn(userDetails.getUserId(), request.getSignCode());
        return ApiResult.success();
    }

    @PostMapping("/{id}/finish")
    public ApiResult<Void> finishSeat(@AuthenticationPrincipal JwtUserDetails userDetails,
                                      @PathVariable Long id) {
        bookingService.finishSeat(id, userDetails.getUserId());
        return ApiResult.success();
    }

    @PostMapping("/{id}/leave")
    public ApiResult<Void> leaveSeat(@AuthenticationPrincipal JwtUserDetails userDetails,
                                     @PathVariable Long id) {
        bookingService.leaveSeat(id, userDetails.getUserId());
        return ApiResult.success();
    }

    @PostMapping("/{id}/back")
    public ApiResult<Void> backToSeat(@AuthenticationPrincipal JwtUserDetails userDetails,
                                      @PathVariable Long id) {
        bookingService.backToSeat(id, userDetails.getUserId());
        return ApiResult.success();
    }

    @GetMapping("/current")
    public ApiResult<Map<String, Object>> getCurrentStudy(@AuthenticationPrincipal JwtUserDetails userDetails) {
        return ApiResult.success(bookingService.getCurrentStudyInfo(userDetails.getUserId()));
    }

    @GetMapping("/current-code")
    public ApiResult<Map<String, Object>> getCurrentCode(@AuthenticationPrincipal JwtUserDetails userDetails) {
        return ApiResult.success(bookingService.getCurrentSignCode(userDetails.getUserId()));
    }
}
