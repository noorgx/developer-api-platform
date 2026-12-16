# WebhooksApi

All URIs are relative to *http://localhost:8000*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**createWebhookEndpoint**](WebhooksApi.md#createwebhookendpoint) | **POST** /v2/webhook_endpoints | Register a webhook endpoint (the signing secret is returned once) |
| [**listEvents**](WebhooksApi.md#listevents) | **GET** /v2/events | Events of the account, newest first (what webhooks deliver) |
| [**listWebhookEndpoints**](WebhooksApi.md#listwebhookendpoints) | **GET** /v2/webhook_endpoints | List webhook endpoints |
| [**redeliverEvent**](WebhooksApi.md#redeliverevent) | **POST** /v2/events/{id}/redeliver | Send an event to all endpoints again (after fixing a receiver) |



## createWebhookEndpoint

> WebhookEndpointWithSecret createWebhookEndpoint(idempotencyKey, webhookEndpointCreate)

Register a webhook endpoint (the signing secret is returned once)

### Example

```ts
import {
  Configuration,
  WebhooksApi,
} from '@lanefield/freight';
import type { CreateWebhookEndpointRequest } from '@lanefield/freight';

async function example() {
  console.log("🚀 Testing @lanefield/freight SDK...");
  const config = new Configuration({ 
    // To configure API key authorization: apiKey
    apiKey: "YOUR API KEY",
    // To configure OAuth2 access token for authorization: oauth2 application
    accessToken: "YOUR ACCESS TOKEN",
  });
  const api = new WebhooksApi(config);

  const body = {
    // string | A unique key per logical request (UUID). Kept 24 hours.
    idempotencyKey: idempotencyKey_example,
    // WebhookEndpointCreate
    webhookEndpointCreate: ...,
  } satisfies CreateWebhookEndpointRequest;

  try {
    const data = await api.createWebhookEndpoint(body);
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
| **webhookEndpointCreate** | [WebhookEndpointCreate](WebhookEndpointCreate.md) |  | |

### Return type

[**WebhookEndpointWithSecret**](WebhookEndpointWithSecret.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2 application](../README.md#oauth2-application)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`, `application/problem+json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **201** | Created |  -  |
| **200** | Replay of an earlier request with the same Idempotency-Key |  -  |
| **400** | Error |  -  |
| **401** | Error |  -  |
| **409** | Error |  -  |
| **422** | Error |  -  |
| **429** | Rate limit reached for the account\&#39;s plan |  * Retry-After - Seconds to wait <br>  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## listEvents

> ListEvents200Response listEvents(limit)

Events of the account, newest first (what webhooks deliver)

### Example

```ts
import {
  Configuration,
  WebhooksApi,
} from '@lanefield/freight';
import type { ListEventsRequest } from '@lanefield/freight';

async function example() {
  console.log("🚀 Testing @lanefield/freight SDK...");
  const config = new Configuration({ 
    // To configure API key authorization: apiKey
    apiKey: "YOUR API KEY",
    // To configure OAuth2 access token for authorization: oauth2 application
    accessToken: "YOUR ACCESS TOKEN",
  });
  const api = new WebhooksApi(config);

  const body = {
    // number (optional)
    limit: 56,
  } satisfies ListEventsRequest;

  try {
    const data = await api.listEvents(body);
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

### Return type

[**ListEvents200Response**](ListEvents200Response.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2 application](../README.md#oauth2-application)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`, `application/problem+json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Events with their delivery state |  -  |
| **400** | Error |  -  |
| **401** | Error |  -  |
| **422** | Error |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## listWebhookEndpoints

> ListWebhookEndpoints200Response listWebhookEndpoints()

List webhook endpoints

### Example

```ts
import {
  Configuration,
  WebhooksApi,
} from '@lanefield/freight';
import type { ListWebhookEndpointsRequest } from '@lanefield/freight';

async function example() {
  console.log("🚀 Testing @lanefield/freight SDK...");
  const config = new Configuration({ 
    // To configure API key authorization: apiKey
    apiKey: "YOUR API KEY",
    // To configure OAuth2 access token for authorization: oauth2 application
    accessToken: "YOUR ACCESS TOKEN",
  });
  const api = new WebhooksApi(config);

  try {
    const data = await api.listWebhookEndpoints();
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters

This endpoint does not need any parameter.

### Return type

[**ListWebhookEndpoints200Response**](ListWebhookEndpoints200Response.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2 application](../README.md#oauth2-application)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`, `application/problem+json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Endpoints |  -  |
| **400** | Error |  -  |
| **401** | Error |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## redeliverEvent

> redeliverEvent(id)

Send an event to all endpoints again (after fixing a receiver)

### Example

```ts
import {
  Configuration,
  WebhooksApi,
} from '@lanefield/freight';
import type { RedeliverEventRequest } from '@lanefield/freight';

async function example() {
  console.log("🚀 Testing @lanefield/freight SDK...");
  const config = new Configuration({ 
    // To configure API key authorization: apiKey
    apiKey: "YOUR API KEY",
    // To configure OAuth2 access token for authorization: oauth2 application
    accessToken: "YOUR ACCESS TOKEN",
  });
  const api = new WebhooksApi(config);

  const body = {
    // string
    id: id_example,
  } satisfies RedeliverEventRequest;

  try {
    const data = await api.redeliverEvent(body);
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

`void` (Empty response body)

### Authorization

[apiKey](../README.md#apiKey), [oauth2 application](../README.md#oauth2-application)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/problem+json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **202** | Queued |  -  |
| **400** | Error |  -  |
| **401** | Error |  -  |
| **404** | Error |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

