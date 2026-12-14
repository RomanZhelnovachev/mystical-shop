package com.mysticalshop.auth_service.controller;

import com.mysticalshop.auth_service.dto.request.ChangePasswordRequest;
import com.mysticalshop.auth_service.dto.request.CredentialsRequest;
import com.mysticalshop.auth_service.dto.request.RefreshRequest;
import com.mysticalshop.auth_service.dto.response.AuthResponse;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.ProblemDetail;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

@OpenAPIDefinition(
        info = @Info(
                title = "API аутентификации",
                version = "v1",
                description = "Регистрация пользователей, выдача и обновление токенов, выход и смена пароля. "
                        + "Refresh-токен передаётся клиенту только при выдаче и последующей ротации; "
                        + "при обновлении старый токен становится недействительным."
        )
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Access-токен JWT из ответа регистрации, входа или обновления токенов."
)
@Tag(name = "Аутентификация", description = "Управление учётной записью и токенами доступа")
@RequestMapping("/api/v1/auth")
public interface AuthController {

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Зарегистрировать пользователя",
            description = "Создаёт учётную запись с ролью USER и возвращает access- и refresh-токены. "
                    + "Email нормализуется (пробелы по краям удаляются, регистр игнорируется)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Учётная запись создана",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AuthResponse.class),
                            examples = @ExampleObject(value = "{\"userId\":1,\"email\":\"user@example.com\","
                                    + "\"accessToken\":\"eyJ...\",\"refreshToken\":\"random-token\","
                                    + "\"accessTokenExpiresAt\":\"2026-12-14T12:00:00Z\"}"))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные или пароль длиннее 72 байт UTF-8",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Email уже зарегистрирован",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    AuthResponse register(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Email и пароль для новой учётной записи",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = CredentialsRequest.class),
                            examples = @ExampleObject(value = "{\"email\":\"user@example.com\","
                                    + "\"password\":\"correct-horse-battery\"}"))
            )
            @Valid @RequestBody CredentialsRequest request);

    @PostMapping("/login")
    @Operation(summary = "Войти", description = "Проверяет email и пароль и выдаёт новую пару токенов.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Вход выполнен",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AuthResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные или пароль длиннее 72 байт UTF-8",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Неверный email или пароль",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    AuthResponse login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Email и пароль зарегистрированного пользователя",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = CredentialsRequest.class),
                            examples = @ExampleObject(value = "{\"email\":\"user@example.com\","
                                    + "\"password\":\"correct-horse-battery\"}"))
            )
            @Valid @RequestBody CredentialsRequest request);

    @PostMapping("/refresh")
    @Operation(
            summary = "Обновить токены",
            description = "Проверяет refresh-токен, отзывает его и возвращает новую пару токенов. "
                    + "Каждый refresh-токен одноразовый: используйте только токен из последнего успешного ответа."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Токены обновлены",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AuthResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некорректное тело запроса",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Refresh-токен недействителен, отозван или просрочен",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    AuthResponse refresh(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Refresh-токен из последнего успешного ответа",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = RefreshRequest.class),
                            examples = @ExampleObject(value = "{\"refreshToken\":\"random-token\"}"))
            )
            @Valid @RequestBody RefreshRequest request);

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Выйти",
            description = "Отзывает переданный refresh-токен. Повторный вызов для уже отозванного или неизвестного "
                    + "токена также завершается успешно. Access-токен продолжает действовать до истечения срока."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Токен отозван или уже недействителен"),
            @ApiResponse(responseCode = "400", description = "Некорректное тело запроса",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    void logout(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Refresh-токен для отзыва",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = RefreshRequest.class),
                            examples = @ExampleObject(value = "{\"refreshToken\":\"random-token\"}"))
            )
            @Valid @RequestBody RefreshRequest request);

    @PostMapping("/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Изменить пароль",
            description = "Требует access-токен в заголовке Authorization: Bearer. "
                    + "После успешной смены пароля все refresh-токены пользователя отзываются.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Пароль изменён"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные или неверный текущий пароль",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Access-токен отсутствует, недействителен или просрочен",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    void changePassword(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Текущий и новый пароль",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ChangePasswordRequest.class),
                            examples = @ExampleObject(value = "{\"currentPassword\":\"old-password\","
                                    + "\"newPassword\":\"new-password-123\"}"))
            )
            @Valid @RequestBody ChangePasswordRequest request);

}
