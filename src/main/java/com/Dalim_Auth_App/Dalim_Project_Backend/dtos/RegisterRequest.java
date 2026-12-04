package com.Dalim_Auth_App.Dalim_Project_Backend.dtos;

public record RegisterRequest(
        String name,
        String email,
        String password
) {
}