/**
 * Excepciones de dominio de MentorMind.
 *
 * Convencion de uso:
 * - BadRequestException: datos invalidos o reglas de negocio basicas incumplidas.
 * - DuplicateResourceException: conflicto por valores unicos ya existentes.
 * - ForbiddenActionException: usuario autenticado sin permiso sobre el recurso.
 * - InvalidCredentialsException: credenciales invalidas en autenticacion.
 * - NotFoundException: recurso inexistente o no visible para la operacion.
 *
 * La traduccion a respuestas HTTP vive centralizada en GlobalExceptionHandler.
 */
package com.mentormind.backend.exceptions;
