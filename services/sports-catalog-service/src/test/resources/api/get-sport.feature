Feature: Retrieve sports
Background:
  * url baseUrl
  * def create = read('classpath:api/helpers/create-sport.feature')

Scenario: Retrieve a sport by ID and name
  * def created = call create
  Given path 'sports', created.sport.id
  When method get
  Then status 200
  And match response == created.sport
  Given path 'sports', 'by-name', created.name
  When method get
  Then status 200
  And match response == created.sport

Scenario: A missing sport returns not found
  * def id = java.util.UUID.randomUUID() + ''
  Given path 'sports', id
  When method get
  Then status 404
  And match response == { timestamp: '#string', status: 404, error: 'Not Found', message: '#("Sport not found: " + id)', path: '#("/sports/" + id)' }
