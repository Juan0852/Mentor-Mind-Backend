/**
 * DTO naming and mutability conventions.
 *
 * Naming:
 * - Request DTOs must end with RequestDTO.
 * - Response DTOs must end with ResponseDTO.
 *
 * Request DTOs:
 * - Mutable.
 * - Empty constructor.
 * - Getters and setters.
 * - Used only to receive client input.
 *
 * Response DTOs:
 * - Immutable.
 * - Final fields.
 * - Full constructor.
 * - Getters only.
 * - No empty constructor and no setters.
 */
package com.mentormind.backend.dtos;
