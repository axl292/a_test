Feature: CPS-1 Consumers and Tradelines REST API
  As a consumer-data analyst
  I want to create consumers, add tradelines to them, and read them back via a REST API
  So that consumer credit profiles can be managed with in-memory storage and input validation

  @P1-FR-01 @P1-FR-07 @FR-001 @FR-007 @FR-008 @AC-1 @NFR-004 @NFR-012 @happy @smoke
  Scenario: Create a consumer with valid data returns 201 and generated fields
    Given the service has a deterministic UTC clock at "2026-11-30T17:55:00Z"
    When a client posts a consumer with firstName "Ada", lastName "Lovelace", and dateOfBirth "1985-12-10" to "/api/v1/consumers"
    Then the response status is 201
    And the response Location header points to the created consumer resource
    And the response body contains a server-generated UUID "id", firstName "Ada", lastName "Lovelace", dateOfBirth "1985-12-10", and UTC createdAt ending with "Z"
    And no extra PII fields beyond the Consumer schema are stored

  @P1-FR-02 @FR-002 @FR-008 @happy @smoke
  Scenario: Get an existing consumer by id returns 200
    Given an existing consumer with firstName "Ada", lastName "Lovelace", and dateOfBirth "1985-12-10"
    When a client requests GET "/api/v1/consumers/{consumerId}"
    Then the response status is 200
    And the response body contains the consumer's id, firstName "Ada", lastName "Lovelace", dateOfBirth "1985-12-10", and UTC createdAt

  @P1-FR-02 @FR-002 @NFR-001 @not-found
  Scenario: Get an unknown consumer by id returns 404 problem+json
    Given no consumer exists with id "00000000-0000-0000-0000-000000000999"
    When a client requests GET "/api/v1/consumers/00000000-0000-0000-0000-000000000999"
    Then the response status is 404
    And the response content type is "application/problem+json"
    And the problem body includes "type", "title", "status" 404, and "detail"

  @P1-FR-03 @FR-003 @AS-02 @happy @assumed @smoke
  Scenario: List all consumers returns all created consumers in insertion order
    Given consumer "Ada Lovelace" was created before consumer "Grace Hopper"
    When a client requests GET "/api/v1/consumers"
    Then the response status is 200
    And the response body is an unpaginated JSON array containing "Ada Lovelace" followed by "Grace Hopper"

  @P1-FR-03 @FR-003 @EC-014 @edge
  Scenario: List consumers when none exist returns an empty array
    Given no consumers have been created
    When a client requests GET "/api/v1/consumers"
    Then the response status is 200
    And the response body is an empty JSON array

  @FR-001 @AS-01 @edge @assumed
  Scenario: Duplicate consumers with identical name and dateOfBirth are allowed
    Given an existing consumer with firstName "Ada", lastName "Lovelace", and dateOfBirth "1985-12-10"
    When a client posts another consumer with firstName "Ada", lastName "Lovelace", and dateOfBirth "1985-12-10" to "/api/v1/consumers"
    Then the response status is 201
    And the newly created consumer has a distinct server-generated UUID "id"

  @P1-FR-04 @P1-FR-07 @FR-004 @FR-007 @FR-010 @FR-011 @FR-013 @CR-002 @CR-004 @CR-007 @NFR-003 @happy @smoke
  Scenario: Create a tradeline for an existing consumer returns 201 with generated fields
    Given an existing consumer in the system
    When a client posts a tradeline with creditorName "Example Bank", accountType "CREDIT_CARD", accountNumberLast4 "4821", balance 500.00, creditLimit 1000.00, and openedDate "2020-03-15" to "/api/v1/consumers/{consumerId}/tradelines"
    Then the response status is 201
    And the response Location header points to the created tradeline resource under that consumer
    And the response body contains a server-generated UUID "id", the path "consumerId", UTC "createdAt" ending with "Z", and accountNumberLast4 "4821"
    And the response body does not contain a "status" field

  @P1-FR-04 @FR-004 @AC-3 @EC-002 @NFR-001 @not-found
  Scenario: Post a tradeline for an unknown consumer returns 404 and stores nothing
    Given no consumer exists with id "00000000-0000-0000-0000-000000000999"
    When a client posts a valid tradeline to "/api/v1/consumers/00000000-0000-0000-0000-000000000999/tradelines"
    Then the response status is 404
    And the response content type is "application/problem+json"
    And no tradeline is stored in the repository

  @P1-FR-05 @FR-005 @FR-013 @AC-5 @EC-004 @AS-02 @happy @assumed @smoke
  Scenario: List tradelines for a consumer returns only that consumer's tradelines
    Given consumer A owns two tradelines "Bank One" and "Bank Two" created in that order
    And consumer B owns one tradeline "Other Bank"
    When a client requests GET "/api/v1/consumers/{consumerAId}/tradelines"
    Then the response status is 200
    And the response body contains only consumer A's tradelines "Bank One" followed by "Bank Two"
    And consumer B's tradeline "Other Bank" is not included

  @P1-FR-05 @FR-005 @EC-015 @edge
  Scenario: List tradelines for an existing consumer with no tradelines returns an empty array
    Given an existing consumer with no tradelines
    When a client requests GET "/api/v1/consumers/{consumerId}/tradelines"
    Then the response status is 200
    And the response body is an empty JSON array

  @P1-FR-05 @FR-005 @EC-006 @NFR-001 @not-found
  Scenario: List tradelines for an unknown consumer returns 404
    Given no consumer exists with id "00000000-0000-0000-0000-000000000999"
    When a client requests GET "/api/v1/consumers/00000000-0000-0000-0000-000000000999/tradelines"
    Then the response status is 404
    And the response content type is "application/problem+json"

  @P1-FR-06 @FR-006 @FR-013 @happy @smoke
  Scenario: Get a tradeline belonging to the requested consumer returns 200
    Given consumer A owns tradeline T1
    When a client requests GET "/api/v1/consumers/{consumerAId}/tradelines/{T1Id}"
    Then the response status is 200
    And the response body contains tradeline T1 with consumerId equal to consumer A's id

  @P1-FR-06 @FR-006 @FR-013 @AC-6 @EC-005 @NFR-001 @not-found
  Scenario: Tradeline requested under the wrong consumer returns 404 without revealing existence
    Given consumer A owns tradeline T1
    And consumer B exists in the system
    When a client requests GET "/api/v1/consumers/{consumerBId}/tradelines/{T1Id}"
    Then the response status is 404
    And the response content type is "application/problem+json"
    And the problem body does not reveal that tradeline T1 exists under another consumer
    And the 404 problem body has the same shape as an unknown tradelineId lookup

  @P1-FR-06 @FR-006 @EC-007 @NFR-001 @not-found
  Scenario: Get an unknown tradeline under an existing consumer returns 404
    Given consumer A exists in the system
    And no tradeline exists with id "00000000-0000-0000-0000-000000000888"
    When a client requests GET "/api/v1/consumers/{consumerAId}/tradelines/00000000-0000-0000-0000-000000000888"
    Then the response status is 404
    And the response content type is "application/problem+json"
    And the problem body includes "type", "title", "status" 404, and "detail"

  @FR-009 @FR-012 @AC-2 @EC-001 @EC-013 @NFR-001 @NFR-005 @validation
  Scenario: Consumer with future dateOfBirth returns 400 problem+json without echoing submitted value
    Given the service has a deterministic UTC clock at "2026-11-30T17:55:00Z"
    When a client posts a consumer with firstName "Ada", lastName "Lovelace", and dateOfBirth "2027-01-01" to "/api/v1/consumers"
    Then the response status is 400
    And the response content type is "application/problem+json"
    And the problem body includes "type", "title", "status" 400, "detail", and an "errors" array
    And the "errors" array contains an entry with field "dateOfBirth" and a validation message
    And the problem body does not echo "2027-01-01"
    And no consumer is stored in the repository

  @FR-009 @FR-012 @EC-008 @EC-013 @NFR-001 @NFR-005 @NFR-008 @validation
  Scenario: Consumer younger than 18 years old returns 400 on dateOfBirth
    Given the service has a deterministic UTC clock at "2026-11-30T17:55:00Z"
    When a client posts a consumer with firstName "Young", lastName "Person", and dateOfBirth "2008-12-01" to "/api/v1/consumers"
    Then the response status is 400
    And the response content type is "application/problem+json"
    And the "errors" array contains an entry with field "dateOfBirth" and a validation message
    And the problem body does not echo "2008-12-01"

  @FR-009 @NFR-008 @AS-05 @edge @assumed
  Scenario: Consumer on their exact 18th birthday in UTC is accepted
    Given the service has a deterministic UTC clock at "2026-11-30T00:05:00Z"
    When a client posts a consumer with firstName "Eighteen", lastName "Today", and dateOfBirth "2008-11-30" to "/api/v1/consumers"
    Then the response status is 201

  @FR-009 @FR-012 @EC-012 @EC-013 @NFR-001 @NFR-005 @validation
  Scenario Outline: Consumer input validation rejects blank or over-length names
    When a client posts a consumer with firstName "<firstName>" and lastName "<lastName>" and valid dateOfBirth "1985-12-10"
    Then the response status is 400
    And the response content type is "application/problem+json"
    And the "errors" array contains an entry for field "<errorField>"
    And the problem body does not echo the submitted "<errorField>" value

    Examples:
      | firstName | lastName | errorField |
      | "   "     | Lovelace | firstName  |
      | Ada       | AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA | lastName |

  @FR-010 @FR-012 @AC-4 @EC-003 @EC-013 @NFR-001 @NFR-005 @validation
  Scenario: Tradeline with negative balance returns 400 without echoing submitted value
    Given an existing consumer in the system
    When a client posts a tradeline with accountType "AUTO_LOAN", accountNumberLast4 "1234", and balance -10.00 to "/api/v1/consumers/{consumerId}/tradelines"
    Then the response status is 400
    And the response content type is "application/problem+json"
    And the "errors" array contains an entry with field "balance" and a validation message
    And the problem body does not echo "-10.00"

  @FR-010 @FR-012 @CR-003 @EC-009 @EC-013 @NFR-001 @NFR-005 @validation
  Scenario Outline: CREDIT_CARD tradeline without positive creditLimit returns 400
    Given an existing consumer in the system
    When a client posts a "CREDIT_CARD" tradeline with creditLimit <creditLimit> to "/api/v1/consumers/{consumerId}/tradelines"
    Then the response status is 400
    And the response content type is "application/problem+json"
    And the "errors" array contains an entry with field "creditLimit" and a validation message

    Examples:
      | creditLimit |
      | null        |
      | 0.00        |

  @FR-010 @CR-002 @CR-003 @AS-04 @edge @assumed
  Scenario Outline: Non-CREDIT_CARD tradeline accepts omitted or positive creditLimit
    Given an existing consumer in the system
    When a client posts a "<accountType>" tradeline with creditLimit <creditLimit> to "/api/v1/consumers/{consumerId}/tradelines"
    Then the response status is 201

    Examples:
      | accountType | creditLimit |
      | MORTGAGE    | null        |
      | AUTO_LOAN   | 15000.00    |

  @FR-010 @FR-012 @NFR-003 @NFR-005 @EC-010 @EC-013 @validation
  Scenario: Full account number in accountNumberLast4 is rejected with 400 and never stored
    Given an existing consumer in the system
    When a client posts a tradeline with accountNumberLast4 "4111111111114821" to "/api/v1/consumers/{consumerId}/tradelines"
    Then the response status is 400
    And the response content type is "application/problem+json"
    And the "errors" array contains an entry with field "accountNumberLast4" and a validation message
    And the problem body does not echo "4111111111114821"
    And no tradeline is stored in the repository

  @FR-010 @FR-012 @EC-011 @NFR-008 @AS-05 @validation @assumed
  Scenario Outline: Tradeline openedDate rejects future dates and accepts today in UTC
    Given an existing consumer in the system
    And the service has a deterministic UTC clock at "2026-11-30T17:55:00Z"
    When a client posts an "AUTO_LOAN" tradeline with openedDate "<openedDate>" to "/api/v1/consumers/{consumerId}/tradelines"
    Then the response status is <status>

    Examples:
      | openedDate | status |
      | 2026-12-01 | 400    |
      | 2026-11-30 | 201    |

  @FR-010 @FR-012 @EC-012 @EC-013 @NFR-001 @NFR-005 @validation
  Scenario: Tradeline creditorName validation rejects blank or over-100-character values
    Given an existing consumer in the system
    When a client posts a tradeline with creditorName "   " to "/api/v1/consumers/{consumerId}/tradelines"
    Then the response status is 400
    And the response content type is "application/problem+json"
    And the "errors" array contains an entry with field "creditorName" and a validation message

  @FR-010 @FR-012 @AS-09 @validation @assumed
  Scenario: Tradeline balance with more than 2 decimal places returns 400
    Given an existing consumer in the system
    When a client posts a tradeline with balance 10.123 to "/api/v1/consumers/{consumerId}/tradelines"
    Then the response status is 400
    And the response content type is "application/problem+json"
    And the "errors" array contains an entry with field "balance" and a validation message

  @FR-004 @AS-10 @edge @assumed
  Scenario: Duplicate tradelines under the same consumer are allowed
    Given an existing consumer with a tradeline for creditorName "Example Bank" and accountNumberLast4 "4821"
    When a client posts another tradeline for the same consumer with creditorName "Example Bank" and accountNumberLast4 "4821"
    Then the response status is 201
    And the newly created tradeline has a distinct server-generated UUID "id"

  @P1-FR-07 @FR-007 @NFR-003 @NFR-004 @EC-016 @AS-08 @edge @assumed
  Scenario: Client-supplied server fields and extra PII fields are ignored
    Given an existing consumer in the system
    When a client posts a tradeline including client-supplied id "11111111-1111-1111-1111-111111111111", createdAt "2000-01-01T00:00:00Z", consumerId "22222222-2222-2222-2222-222222222222", accountNumber "4111111111114821", and ssn "000-00-0000"
    Then the response status is 201
    And the stored tradeline has a server-generated UUID "id" different from "11111111-1111-1111-1111-111111111111"
    And the stored tradeline has "consumerId" equal to the path consumerId
    And the stored tradeline does not contain "accountNumber" or "ssn"

  @FR-002 @FR-005 @FR-006 @NFR-001 @AS-03 @not-found @assumed
  Scenario: Malformed UUID in path returns 404 problem+json
    When a client requests GET "/api/v1/consumers/not-a-uuid"
    Then the response status is 404
    And the response content type is "application/problem+json"
    And the problem body includes "type", "title", "status" 404, and "detail"

  @NFR-001 @NFR-005 @AS-07 @validation @assumed
  Scenario: Malformed JSON request body returns 400 problem+json without echoing content
    When a client posts malformed JSON "{invalid-json" to "/api/v1/consumers"
    Then the response status is 400
    And the response content type is "application/problem+json"
    And the problem body includes "type", "title", "status" 400, and "detail"
    And the problem body does not echo "{invalid-json"

  @P1-FR-01 @P1-FR-04 @FR-001 @FR-011 @AS-06 @happy @assumed
  Scenario: Location headers match resource paths on consumer and tradeline creation
    When a client creates a consumer via POST "/api/v1/consumers"
    Then the response Location header matches "/api/v1/consumers/{consumerId}"
    When a client creates a tradeline via POST "/api/v1/consumers/{consumerId}/tradelines"
    Then the response Location header matches "/api/v1/consumers/{consumerId}/tradelines/{tradelineId}"
    And requesting GET on that Location header returns 200

  @FR-001 @FR-004 @NFR-002 @nfr
  Scenario: Repository seam allows swapping storage implementation without changing service behavior
    Given ConsumerService and TradelineService are wired to an alternate ConsumerRepository and TradelineRepository implementation
    When a consumer and a tradeline are created and queried through the services
    Then the service behavior and returned DTOs are identical to using the in-memory repository implementations

  @FR-008 @FR-009 @FR-010 @NFR-008 @nfr
  Scenario: Clock-injected determinism controls age, openedDate, and createdAt
    Given the service has a deterministic UTC clock fixed at "2026-11-30T17:55:00Z"
    When a consumer and a tradeline are created
    Then both records have "createdAt" equal to "2026-11-30T17:55:00Z"
    And the 18-year age check and tradeline openedDate check evaluate against "2026-11-30"
