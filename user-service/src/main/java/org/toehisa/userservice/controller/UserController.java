package org.toehisa.userservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.toehisa.userservice.data.dto.UserRequestDto;
import org.toehisa.userservice.data.dto.UserResponseDto;
import org.toehisa.userservice.service.UserService;

import java.util.List;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Управление пользователями")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить пользователя по ID")
    public EntityModel<UserResponseDto> getById(@PathVariable UUID id) {
        UserResponseDto user = userService.getUserById(id);
        return toModel(user);
    }

    @GetMapping
    @Operation(summary = "Получить список всех пользователей")
    public CollectionModel<EntityModel<UserResponseDto>> getAll() {
        List<EntityModel<UserResponseDto>> users = userService.getAllUsers().stream()
                .map(this::toModel)
                .toList();

        return CollectionModel.of(
                users,
                linkTo(methodOn(UserController.class).getAll()).withSelfRel()
        );
    }

    @PostMapping
    @Operation(summary = "Создать нового пользователя")
    public ResponseEntity<EntityModel<UserResponseDto>> create(@RequestBody UserRequestDto dto) {
        UserResponseDto created = userService.createUser(dto);
        EntityModel<UserResponseDto> model = toModel(created);
        return ResponseEntity.status(HttpStatus.CREATED).body(model);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить данные пользователя")
    public EntityModel<UserResponseDto> update(@PathVariable UUID id, @RequestBody UserRequestDto dto) {
        UserResponseDto updated = userService.updateUser(id, dto);
        return toModel(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить пользователя")
    public void delete(@PathVariable UUID id) {
        userService.deleteUser(id);
    }

    private EntityModel<UserResponseDto> toModel(UserResponseDto user) {
        return EntityModel.of(
                user,
                linkTo(methodOn(UserController.class).getById(user.id())).withSelfRel(),
                linkTo(methodOn(UserController.class).getAll()).withRel("users")
        );
    }
}