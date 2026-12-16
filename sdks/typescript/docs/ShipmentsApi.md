# ShipmentsApi

All URIs are relative to *http://localhost:8000*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**cancelShipment**](ShipmentsApi.md#cancelshipment) | **POST** /v2/shipments/{id}/cancel | Cancel a shipment that has not been picked up |
| [**createShipment**](ShipmentsApi.md#createshipment) | **POST** /v2/shipments | Create a shipment |
| [**getShipment**](ShipmentsApi.md#getshipment) | **GET** /v2/shipments/{id} | Get a shipment |
| [**listShipments**](ShipmentsApi.md#listshipments) | **GET** /v2/shipments | List shipments, newest first |



## cancelShipment

> Shipment cancelShipment(id, idempotencyKey)

Cancel a shipment that has not been picked up

### Example

```ts
import {
  Configuration,
  ShipmentsApi,
} from '@lanefield/freight';
import type { CancelShipmentRequest } from '@lanefield/freight';

async function example() {
  console.log("🚀 Testing @lanefield/freight SDK...");
  const config = new Configuration({ 
    // To configure API key authorization: apiKey
    apiKey: "YOUR API KEY",
    // To configure OAuth2 access token for authorization: oauth2 application
    accessToken: "YOUR ACCESS TOKEN",
  });
  const api = new ShipmentsApi(config);

  const body = {
    // string
    id: id_example,
    // string | A unique key per logical request (UUID). Kept 24 hours.
    idempotencyKey: idempotencyKey_example,
  } satisfies CancelShipmentRequest;

  try {
    const data = await api.cancelShipment(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **id** | `string` |  | [Defaults to `undefined`] |
| **idempotencyKey** | `string` | A unique key per logical request (UUID). Kept 24 hours. | [Defaults to `undefined`] |

### Return type

[**Shipment**](Shipment.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2 application](../README.md#oauth2-application)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`, `application/problem+json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Cancelled |  -  |
| **400** | Error |  -  |
| **401** | Error |  -  |
| **404** | Error |  -  |
| **409** | Error |  -  |
| **429** | Rate limit reached for the account\&#39;s plan |  * Retry-After - Seconds to wait <br>  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## createShipment

> Shipment createShipment(idempotencyKey, shipmentCreate)

Create a shipment

### Example

```ts
import {
  Configuration,
  ShipmentsApi,
} from '@lanefield/freight';
import type { CreateShipmentRequest } from '@lanefield/freight';

async function example() {
  console.log("🚀 Testing @lanefield/freight SDK...");
  const config = new Configuration({ 
    // To configure API key authorization: apiKey
    apiKey: "YOUR API KEY",
    // To configure OAuth2 access token for authorization: oauth2 application
    accessToken: "YOUR ACCESS TOKEN",
  });
  const api = new ShipmentsApi(config);

  const body = {
    // string | A unique key per logical request (UUID). Kept 24 hours.
    idempotencyKey: idempotencyKey_example,
    // ShipmentCreate
    shipmentCreate: ...,
  } satisfies CreateShipmentRequest;

  try {
    const data = await api.createShipment(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **idempotencyKey** | `string` | A unique key per logical request (UUID). Kept 24 hours. | [Defaults to `undefined`] |
| **shipmentCreate** | [ShipmentCreate](ShipmentCreate.md) |  | |

### Return type

[**Shipment**](Shipment.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2 application](../README.md#oauth2-application)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`, `application/problem+json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **201** | Created |  * RateLimit-Limit -  <br>  * RateLimit-Remaining -  <br>  * RateLimit-Reset -  <br>  |
| **200** | Replay of an earlier request with the same Idempotency-Key |  -  |
| **400** | Error |  -  |
| **401** | Error |  -  |
| **409** | Error |  -  |
| **422** | Error |  -  |
| **429** | Rate limit reached for the account\&#39;s plan |  * Retry-After - Seconds to wait <br>  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## getShipment

> Shipment getShipment(id)

Get a shipment

### Example

```ts
import {
  Configuration,
  ShipmentsApi,
} from '@lanefield/freight';
import type { GetShipmentRequest } from '@lanefield/freight';

async function example() {
  console.log("🚀 Testing @lanefield/freight SDK...");
  const config = new Configuration({ 
    // To configure API key authorization: apiKey
    apiKey: "YOUR API KEY",
    // To configure OAuth2 access token for authorization: oauth2 application
    accessToken: "YOUR ACCESS TOKEN",
  });
  const api = new ShipmentsApi(config);

  const body = {
    // string
    id: id_example,
  } satisfies GetShipmentRequest;

  try {
    const data = await api.getShipment(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **id** | `string` |  | [Defaults to `undefined`] |

### Return type

[**Shipment**](Shipment.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2 application](../README.md#oauth2-application)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`, `application/problem+json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | The shipment |  -  |
| **400** | Error |  -  |
| **401** | Error |  -  |
| **404** | Error |  -  |
| **429** | Rate limit reached for the account\&#39;s plan |  * Retry-After - Seconds to wait <br>  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## listShipments

> ShipmentPage listShipments(limit, startingAfter, status)

List shipments, newest first

### Example

```ts
import {
  Configuration,
  ShipmentsApi,
} from '@lanefield/freight';
import type { ListShipmentsRequest } from '@lanefield/freight';

async function example() {
  console.log("🚀 Testing @lanefield/freight SDK...");
  const config = new Configuration({ 
    // To configure API key authorization: apiKey
    apiKey: "YOUR API KEY",
    // To configure OAuth2 access token for authorization: oauth2 application
    accessToken: "YOUR ACCESS TOKEN",
  });
  const api = new ShipmentsApi(config);

  const body = {
    // number (optional)
    limit: 56,
    // string | Cursor, the id of the last shipment of the previous page (optional)
    startingAfter: startingAfter_example,
    // ShipmentStatus (optional)
    status: ...,
  } satisfies ListShipmentsRequest;

  try {
    const data = await api.listShipments(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **limit** | `number` |  | [Optional] [Defaults to `20`] |
| **startingAfter** | `string` | Cursor, the id of the last shipment of the previous page | [Optional] [Defaults to `undefined`] |
| **status** | `ShipmentStatus` |  | [Optional] [Defaults to `undefined`] [Enum: created, picked_up, in_transit, out_for_delivery, delivered, cancelled] |

### Return type

[**ShipmentPage**](ShipmentPage.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2 application](../README.md#oauth2-application)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`, `application/problem+json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | A page of shipments |  -  |
| **400** | Error |  -  |
| **401** | Error |  -  |
| **422** | Error |  -  |
| **429** | Rate limit reached for the account\&#39;s plan |  * Retry-After - Seconds to wait <br>  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

