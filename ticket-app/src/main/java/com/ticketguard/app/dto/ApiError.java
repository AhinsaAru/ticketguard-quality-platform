package com.ticketguard.app.dto;

public record ApiError(int status, String error, String message) {
}