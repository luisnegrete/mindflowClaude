@categories @logged
Feature: Categorías del sistema

  Background:
    Given el usuario está autenticado

  @TC-CAT-001
  Scenario: TC-CAT-001 - Listar categorías del sistema
    When lista las categorías del sistema
    Then la respuesta es 200
    And hay al menos una categoría con colorCode hexadecimal

  @TC-CAT-002
  Scenario: TC-CAT-002 - Listar categorías sin autenticación
    When lista las categorías sin token
    Then la respuesta es 401
