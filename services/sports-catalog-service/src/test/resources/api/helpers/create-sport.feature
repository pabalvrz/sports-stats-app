@ignore
Feature: Create a uniquely named sport
Scenario:
  * def name = 'Sport-' + java.util.UUID.randomUUID()
  Given url baseUrl
  And path 'sports'
  And request { name: '#(name)' }
  When method post
  Then status 201
  And match response == { id: '#uuid', name: '#(name)', active: true }
  And match header Location == baseUrl + '/sports/' + response.id
  * def sport = response
