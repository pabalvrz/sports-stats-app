Feature: Update sports
Background:
  * url baseUrl
  * def create = read('classpath:api/helpers/create-sport.feature')
  * def errorShape = { timestamp: '#string', status: '#number', error: '#string', message: '#string', path: '#string' }

Scenario: Update a sport and persist the new name
  * def created = call create
  * def newName = 'Updated-' + java.util.UUID.randomUUID()
  Given path 'sports', created.sport.id
  And request { name: '#(newName)' }
  When method put
  Then status 200
  And match response == { id: '#(created.sport.id)', name: '#(newName)', active: true }
  Given path 'sports', created.sport.id
  When method get
  Then status 200
  And match response.name == newName

Scenario: Reject a duplicate name without changing the sport
  * def first = call create
  * def second = call create
  Given path 'sports', second.sport.id
  And request { name: '#(first.name)' }
  When method put
  Then status 409
  And match response == errorShape
  And match response.message == 'Sport name already exists'
  Given path 'sports', second.sport.id
  When method get
  Then status 200
  And match response == second.sport

Scenario: Updating a missing sport returns not found
  * def id = java.util.UUID.randomUUID() + ''
  Given path 'sports', id
  And request { name: 'Updated' }
  When method put
  Then status 404
  And match response == { timestamp: '#string', status: 404, error: 'Not Found', message: '#("Sport not found: " + id)', path: '#("/sports/" + id)' }
