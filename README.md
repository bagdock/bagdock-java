```
  ----++                                ----++                    ---+++     
  ---+++                                ---++                     ---++      
 ----+---     -----     ---------  --------++ ------     -----   ----++----- 
 ---------+ --------++----------++--------+++--------+ --------++---++---++++
 ---+++---++ ++++---++---+++---++---+++---++---+++---++---++---++------++++  
----++ ---++--------++---++----++---++ ---++---++ ---+---++     -------++    
----+----+---+++---++---++----++---++----++---++---+++--++ --------+---++   
---------++--------+++--------+++--------++ -------+++ -------++---++----++  
 +++++++++   +++++++++- +++---++   ++++++++    ++++++    ++++++  ++++  ++++  
                     --------+++                                             
                       +++++++                                               
```

# bagdock-java

The official Java SDK for the Bagdock API — manage facilities, contacts, tenancies, invoices, marketplace listings, and loyalty programs using the JDK 17+ HttpClient.

[![Maven Central](https://img.shields.io/maven-central/v/com.bagdock/bagdock-java.svg)](https://central.sonatype.com/artifact/com.bagdock/bagdock-java)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

## Install

**Maven:**

```xml
<dependency>
    <groupId>com.bagdock</groupId>
    <artifactId>bagdock-java</artifactId>
    <version>0.1.0</version>
</dependency>
```

**Gradle:**

```groovy
implementation 'com.bagdock:bagdock-java:0.1.0'
```

## Quick start

```java
import com.bagdock.sdk.Bagdock;
import java.util.Map;

var client = new Bagdock(System.getenv("BAGDOCK_API_KEY"));

// List operator facilities
var facilities = client.operator().listFacilities();

// Create a contact
var contact = client.operator().createContact(Map.of(
    "email", "jane@example.com",
    "first_name", "Jane",
    "last_name", "Doe"
));

// Search marketplace
var results = client.marketplace().search();
```

## API reference

### `client.operator()`

| Method | Description |
|--------|-------------|
| `listFacilities()` | List facilities |
| `getFacility(id)` | Get a facility |
| `listContacts()` | List contacts |
| `createContact(data)` | Create a contact |
| `listListings()` | List listings |
| `listTenancies()` | List tenancies |
| `listUnits()` | List units |
| `listInvoices()` | List invoices |

### `client.marketplace()`

| Method | Description |
|--------|-------------|
| `search()` | Search marketplace locations |
| `getListing(id)` | Get a listing |
| `createRental(data)` | Create a rental |
| `getRental(id)` | Get a rental |

### `client.loyalty()`

| Method | Description |
|--------|-------------|
| `listMembers()` | List loyalty members |
| `getMember(id)` | Get a member |
| `awardPoints(data)` | Award points |
| `listRewards()` | List rewards |

## Error handling

```java
import com.bagdock.sdk.BagdockApiException;

try {
    client.operator().getFacility("fac_nonexistent");
} catch (BagdockApiException e) {
    System.err.printf("API error %d: %s%n", e.getStatusCode(), e.getErrorCode());
}
```

## Configuration

| Option | Type | Default | Description |
|--------|------|---------|-------------|
| `apiKey` | `String` | — | **Required.** Your Bagdock API key |
| `baseUrl` | `String` | `https://api.bagdock.com/api/v1` | API base URL |

## License

MIT — see [LICENSE](LICENSE)
