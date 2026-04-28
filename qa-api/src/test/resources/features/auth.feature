@auth
Feature: Autenticación de usuarios
  @TC-AUTH-001
  Scenario: TC-AUTH-001 - Registro exitoso con datos válidos
    When un nuevo usuario realiza el registro
    Then la respuesta es 201
    And la respuesta contiene accessToken y refreshToken

  @logged
  @TC-AUTH-002
  Scenario: TC-AUTH-002 - Registro con email duplicado → 409
    When se intenta registrar con el mismo email del usuario actual
    Then la respuesta es 409

  @logged
  @TC-AUTH-003
  Scenario: TC-AUTH-003 - Registro con username duplicado → 409
    When se intenta registrar con el mismo username del usuario actual
    Then la respuesta es 409

  @TC-AUTH-004
  Scenario: TC-AUTH-004 - Registro con email inválido → 400
    When se intenta registrar con email "not-an-email"
    Then la respuesta es 400

  @TC-AUTH-005
  Scenario: TC-AUTH-005 - Registro con contraseña corta
    When se intenta registrar con contraseña "abc"
    Then la respuesta es 400

  @logged
  @TC-AUTH-006
  Scenario: TC-AUTH-006 - Login con credenciales correctas
    When el usuario hace login con sus credenciales
    Then la respuesta es 200
    And la respuesta contiene accessToken y refreshToken

  @logged
  @TC-AUTH-007
  Scenario: TC-AUTH-007 - Login con password incorrecto → 401
    When el usuario hace login con contraseña incorrecta
    Then la respuesta es 401

  @TC-AUTH-008
  Scenario: TC-AUTH-008 - Login con email inexistente → 401
    When se intenta hacer login con email "nobody@mindflow.dev"
    Then la respuesta es 401

  @logged
  @TC-AUTH-009
  Scenario: TC-AUTH-009 - Refresh con refreshToken válido
    When el usuario usa el refreshToken para obtener nuevos tokens
    Then la respuesta es 200
    And la respuesta contiene un nuevo accessToken

  @TC-AUTH-010
  Scenario: TC-AUTH-010 - Token JWT expirado → 401
    When el usuario hace una petición a un endpoint protegido con un accessToken expirado
    Then la respuesta es 401

  @TC-AUTH-011
  Scenario: TC-AUTH-011 - Request sin token → 401
    When el usuario hace una petición a un endpoint protegido sin token
    Then la respuesta es 401
