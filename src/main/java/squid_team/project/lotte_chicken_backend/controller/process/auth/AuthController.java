package squid_team.project.lotte_chicken_backend.controller.process.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import squid_team.project.lotte_chicken_backend.config.ApiSchemas;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import squid_team.project.lotte_chicken_backend.common.web.enumeration.ResponseCode;
import squid_team.project.lotte_chicken_backend.common.web.response.ResponseApi;
import squid_team.project.lotte_chicken_backend.common.web.response.ResponseMessage;
import squid_team.project.lotte_chicken_backend.controller.dto.auth.ChangePasswordRequest;
import squid_team.project.lotte_chicken_backend.controller.dto.auth.RefreshAccessTokenResponse;
import squid_team.project.lotte_chicken_backend.controller.dto.auth.SignInRequest;
import squid_team.project.lotte_chicken_backend.controller.dto.auth.SignInResponse;
import squid_team.project.lotte_chicken_backend.controller.mapper.auth.AuthControllerMapper;
import squid_team.project.lotte_chicken_backend.exception.MissingFieldException;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.service.AuthService;
import squid_team.project.lotte_chicken_backend.util.CookieUtil;
import squid_team.project.lotte_chicken_backend.util.JwtUtil;


@Tag(name = "01. Xác thực", description = "Đăng nhập JWT, đổi mật khẩu bằng token và quản lý cookie refresh_token.")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    private final AuthService authService;
    private final AuthControllerMapper authControllerMapper;
    private final JwtUtil jwtUtil;
    @Value("${lotte-chicken.expire.day}")
    private Integer expireTimeCookieByDay;


    @io.swagger.v3.oas.annotations.security.SecurityRequirements
    @PostMapping("sign-in")
    @Operation(summary = "Đăng nhập và lấy JWT", description = "Trả data.access_token và thiết lập cookie HttpOnly refresh_token. Token nhập vào nút Authorize.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.SignIn.class)))
    public ResponseEntity<ResponseApi<?>> signIn(@RequestBody SignInRequest request, HttpServletResponse response) {
        if (request.getEmail().isEmpty() || request.getPassword().isEmpty())
            throw new MissingFieldException("Missing field.");
        var data = authService.signIn(authControllerMapper.toDto(request));
        var result = authControllerMapper.toDomain(data);
        var resp = ResponseApi.<SignInResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(result)
                .build();
        CookieUtil.addRefreshTokenCookie(response, jwtUtil, data.getEmail(), expireTimeCookieByDay);
        return ResponseEntity.status(HttpStatus.OK).body(resp);
    }


    @PostMapping("reset-password")
    @Operation(summary = "Đổi mật khẩu bằng token", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Message.class)))
    public ResponseEntity<ResponseApi<?>> changePassword(@RequestBody ChangePasswordRequest request) throws Exception {
        authService.changePassword(request.getToken(), request.getNewPassword());
        var response = ResponseApi.builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(new ResponseMessage("Change password successful"))
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @io.swagger.v3.oas.annotations.security.SecurityRequirements
    @PostMapping("refresh")
    @Operation(summary = "Cấp lại access token qua refresh cookie", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Refresh.class)))
    public ResponseEntity<ResponseApi<?>> refreshAccessToken(HttpServletRequest request) {
        var refreshToken = CookieUtil.getCookieValue(request, "refresh_token")
                .orElseThrow(() -> new ResourceNotFound("Refresh token not found."));
        var data = authService.refreshAccessToken(refreshToken);
        var response = ResponseApi.builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(RefreshAccessTokenResponse.builder()
                        .accessToken(data)
                        .build())
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("logout")
    @Operation(summary = "Đăng xuất và xóa refresh cookie", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Message.class)))
    public ResponseEntity<ResponseApi<?>> logout(HttpServletRequest request, HttpServletResponse response) {
        CookieUtil.getCookieValue(request, "refresh_token")
                .orElseThrow(() -> new ResourceNotFound("Refresh token not found."));
        CookieUtil.deleteCookie(response, "refresh_token", "/");
        var resp = ResponseApi.builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(new ResponseMessage("Logout successful."))
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(resp);
    }
}


