Feature: Activate and deactivate sports
Background:
  * url baseUrl
  * def create = read('classpath:api/helpers/create-sport.feature')

Scenario: Deactivate and reactivate a sport and persist both changes
  * def created = call create
  Given path 'sports', created.sport.id, 'deactivate'
  When method patch
  Then status 200
  And match response.active == false
  Given path 'sports', created.sport.id
  When method get
  Then status 200
  And match response.active == false
  Given path 'sports', created.sport.id, 'activate'
  When method patch
  Then status 200
  And match response.active == true
  Given path 'sports', created.sport.id
  When method get
  Then status 200
  And match response.active == true
  Given path 'sports'
  And param active = true
  When method get
  Then status 200
  And match response contains created.sport

Scenario Outline: Changing a missing sport returns not found
  * def id = java.util.UUID.randomUUID() + ''
  Given path 'sports', id, <action>
  When method patch
  Then status 404
  And match response contains { timestamp: '#string', status: 404, error: 'Not Found' }
  And match response.message == 'Sport not found: ' + id
  And match response.path == '/sports/' + id + '/' + <action>
  Examples:
    | action       |
    | 'activate'   |
    | 'deactivate' |
