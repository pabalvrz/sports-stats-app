Feature: List and filter sports
Background:
  * url baseUrl
  * def create = read('classpath:api/helpers/create-sport.feature')

Scenario: List sports and filter by active state
  * def created = call create
  Given path 'sports'
  When method get
  Then status 200
  And match response contains created.sport
  Given path 'sports', created.sport.id, 'deactivate'
  When method patch
  Then status 200
  Given path 'sports'
  And param active = false
  When method get
  Then status 200
  And match each response contains { active: false }
  And match response contains { id: '#(created.sport.id)', name: '#(created.name)', active: false }
  Given path 'sports'
  And param active = true
  When method get
  Then status 200
  And match each response contains { active: true }
