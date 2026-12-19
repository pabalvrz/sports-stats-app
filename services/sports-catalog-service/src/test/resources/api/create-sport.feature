Feature: Create sports
Background:
  * url baseUrl
  * def create = read('classpath:api/helpers/create-sport.feature')
  * def errorShape = { timestamp: '#string', status: '#number', error: '#string', message: '#string', path: '#string' }

Scenario: Create a sport with a generated ID and Location
  * def created = call create
  Given path 'sports', created.sport.id
  When method get
  Then status 200
  And match response == created.sport

Scenario: Reject a duplicate name
  * def created = call create
  Given path 'sports'
  And request { name: '#(created.name)' }
  When method post
  Then status 409
  And match response == errorShape
  And match response contains { status: 409, error: 'Conflict', message: 'Sport name already exists', path: '/sports' }

Scenario Outline: Reject empty and invalid names
  Given path 'sports'
  And request { name: <name> }
  When method post
  Then status 400
  And match response contains { status: 400, error: 'Bad Request', message: 'Request validation failed', path: '/sports', timestamp: '#string' }
  And match response.fieldErrors contains { field: 'name', message: 'name must not be blank' }
  Examples:
    | name  |
    | ''    |
    | '   ' |
    | null  |
