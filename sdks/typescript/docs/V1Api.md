# V1Api

All URIs are relative to *http://localhost:8000*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**getShipmentV1**](V1Api.md#getshipmentv1) | **GET** /v1/shipments/{id} | Get a shipment (v1, weight in grams) |



## getShipmentV1

> ShipmentV1 getShipmentV1(id)

Get a shipment (v1, weight in grams)

### Example

```ts
import {
  Configuration,
  V1Api,
} from '@lanefield/freight';
import type { GetShipmentV1Request } from '@lanefield/freight';

async function example() {
  console.log("🚀 Testing @lanefield/freight SDK...");
  const config = new Configuration({ 
    // To configure API key authorization: apiKey
    apiKey: "YOUR API KEY",
    // To configure OAuth2 access token for authorization: oauth2 application
    accessToken: "YOUR ACCESS TOKEN",
  });
  const api = new V1Api(config);

  const body = {
    // string
    id: id_example,
  } satisfies GetShipmentV1Request;

  try {
    const data = await api.getShipmentV1(body);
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

[**ShipmentV1**](ShipmentV1.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2 application](../README.md#oauth2-application)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`, `application/problem+json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | The shipment in the v1 shape |  * Deprecation - true <br>  * Sunset - HTTP date after which v1 is removed <br>  |
| **400** | Error |  -  |
| **401** | Error |  -  |
| **404** | Error |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

