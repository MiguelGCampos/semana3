package com.miguel.authorization.dto;

public record CustomErrorResponse(
        int codigo,
        String mensaje
) {

}
