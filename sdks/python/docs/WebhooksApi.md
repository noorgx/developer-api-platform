# lanefield.WebhooksApi

All URIs are relative to *http://localhost:8000*

Method | HTTP request | Description
------------- | ------------- | -------------
[**create_webhook_endpoint**](WebhooksApi.md#create_webhook_endpoint) | **POST** /v2/webhook_endpoints | Register a webhook endpoint (the signing secret is returned once)
[**list_events**](WebhooksApi.md#list_events) | **GET** /v2/events | Events of the account, newest first (what webhooks deliver)
[**list_webhook_endpoints**](WebhooksApi.md#list_webhook_endpoints) | **GET** /v2/webhook_endpoints | List webhook endpoints
[**redeliver_event**](WebhooksApi.md#redeliver_event) | **POST** /v2/events/{id}/redeliver | Send an event to all endpoints again (after fixing a receiver)


# **create_webhook_endpoint**
> WebhookEndpointWithSecret create_webhook_endpoint(idempotency_key, webhook_endpoint_create)

Register a webhook endpoint (the signing secret is returned once)

### Example

* Api Key Authentication (apiKey):
* OAuth Authentication (oauth2):

```python
import lanefield
from lanefield.models.webhook_endpoint_create import WebhookEndpointCreate
from lanefield.models.webhook_endpoint_with_secret import WebhookEndpointWithSecret
from lanefield.rest import ApiException
from pprint import pprint

# Defining the host is optional and defaults to http://localhost:8000
# See configuration.py for a list of all supported configuration parameters.
configuration = lanefield.Configuration(
    host = "http://localhost:8000"
)

# The client must configure the authentication and authorization parameters
# in accordance with the API server security policy.
# Examples for each auth method are provided below, use the example that
# satisfies your auth use case.

# Configure API key authorization: apiKey
configuration.api_key['apiKey'] = os.environ["API_KEY"]

# Uncomment below to setup prefix (e.g. Bearer) for API key, if needed
# configuration.api_key_prefix['apiKey'] = 'Bearer'

configuration.access_token = os.environ["ACCESS_TOKEN"]

# Enter a context with an instance of the API client
with lanefield.ApiClient(configuration) as api_client:
    # Create an instance of the API class
    api_instance = lanefield.WebhooksApi(api_client)
    idempotency_key = 'idempotency_key_example' # str | A unique key per logical request (UUID). Kept 24 hours.
    webhook_endpoint_create = lanefield.WebhookEndpointCreate() # WebhookEndpointCreate | 

    try:
        # Register a webhook endpoint (the signing secret is returned once)
        api_response = api_instance.create_webhook_endpoint(idempotency_key, webhook_endpoint_create)
        print("The response of WebhooksApi->create_webhook_endpoint:\n")
        pprint(api_response)
    except Exception as e:
        print("Exception when calling WebhooksApi->create_webhook_endpoint: %s\n" % e)
```



### Parameters


Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **idempotency_key** | **str**| A unique key per logical request (UUID). Kept 24 hours. | 
 **webhook_endpoint_create** | [**WebhookEndpointCreate**](WebhookEndpointCreate.md)|  | 

### Return type

[**WebhookEndpointWithSecret**](WebhookEndpointWithSecret.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2](../README.md#oauth2)

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json, application/problem+json

### HTTP response details

| Status code | Description | Response headers |
|-------------|-------------|------------------|
**201** | Created |  -  |
**200** | Replay of an earlier request with the same Idempotency-Key |  -  |
**400** | Error |  -  |
**401** | Error |  -  |
**409** | Error |  -  |
**422** | Error |  -  |
**429** | Rate limit reached for the account&#39;s plan |  * Retry-After - Seconds to wait <br>  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **list_events**
> ListEvents200Response list_events(limit=limit)

Events of the account, newest first (what webhooks deliver)

### Example

* Api Key Authentication (apiKey):
* OAuth Authentication (oauth2):

```python
import lanefield
from lanefield.models.list_events200_response import ListEvents200Response
from lanefield.rest import ApiException
from pprint import pprint

# Defining the host is optional and defaults to http://localhost:8000
# See configuration.py for a list of all supported configuration parameters.
configuration = lanefield.Configuration(
    host = "http://localhost:8000"
)

# The client must configure the authentication and authorization parameters
# in accordance with the API server security policy.
# Examples for each auth method are provided below, use the example that
# satisfies your auth use case.

# Configure API key authorization: apiKey
configuration.api_key['apiKey'] = os.environ["API_KEY"]

# Uncomment below to setup prefix (e.g. Bearer) for API key, if needed
# configuration.api_key_prefix['apiKey'] = 'Bearer'

configuration.access_token = os.environ["ACCESS_TOKEN"]

# Enter a context with an instance of the API client
with lanefield.ApiClient(configuration) as api_client:
    # Create an instance of the API class
    api_instance = lanefield.WebhooksApi(api_client)
    limit = 20 # int |  (optional) (default to 20)

    try:
        # Events of the account, newest first (what webhooks deliver)
        api_response = api_instance.list_events(limit=limit)
        print("The response of WebhooksApi->list_events:\n")
        pprint(api_response)
    except Exception as e:
        print("Exception when calling WebhooksApi->list_events: %s\n" % e)
```



### Parameters


Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **limit** | **int**|  | [optional] [default to 20]

### Return type

[**ListEvents200Response**](ListEvents200Response.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2](../README.md#oauth2)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json, application/problem+json

### HTTP response details

| Status code | Description | Response headers |
|-------------|-------------|------------------|
**200** | Events with their delivery state |  -  |
**400** | Error |  -  |
**401** | Error |  -  |
**422** | Error |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **list_webhook_endpoints**
> ListWebhookEndpoints200Response list_webhook_endpoints()

List webhook endpoints

### Example

* Api Key Authentication (apiKey):
* OAuth Authentication (oauth2):

```python
import lanefield
from lanefield.models.list_webhook_endpoints200_response import ListWebhookEndpoints200Response
from lanefield.rest import ApiException
from pprint import pprint

# Defining the host is optional and defaults to http://localhost:8000
# See configuration.py for a list of all supported configuration parameters.
configuration = lanefield.Configuration(
    host = "http://localhost:8000"
)

# The client must configure the authentication and authorization parameters
# in accordance with the API server security policy.
# Examples for each auth method are provided below, use the example that
# satisfies your auth use case.

# Configure API key authorization: apiKey
configuration.api_key['apiKey'] = os.environ["API_KEY"]

# Uncomment below to setup prefix (e.g. Bearer) for API key, if needed
# configuration.api_key_prefix['apiKey'] = 'Bearer'

configuration.access_token = os.environ["ACCESS_TOKEN"]

# Enter a context with an instance of the API client
with lanefield.ApiClient(configuration) as api_client:
    # Create an instance of the API class
    api_instance = lanefield.WebhooksApi(api_client)

    try:
        # List webhook endpoints
        api_response = api_instance.list_webhook_endpoints()
        print("The response of WebhooksApi->list_webhook_endpoints:\n")
        pprint(api_response)
    except Exception as e:
        print("Exception when calling WebhooksApi->list_webhook_endpoints: %s\n" % e)
```



### Parameters

This endpoint does not need any parameter.

### Return type

[**ListWebhookEndpoints200Response**](ListWebhookEndpoints200Response.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2](../README.md#oauth2)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json, application/problem+json

### HTTP response details

| Status code | Description | Response headers |
|-------------|-------------|------------------|
**200** | Endpoints |  -  |
**400** | Error |  -  |
**401** | Error |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **redeliver_event**
> redeliver_event(id)

Send an event to all endpoints again (after fixing a receiver)

### Example

* Api Key Authentication (apiKey):
* OAuth Authentication (oauth2):

```python
import lanefield
from lanefield.rest import ApiException
from pprint import pprint

# Defining the host is optional and defaults to http://localhost:8000
# See configuration.py for a list of all supported configuration parameters.
configuration = lanefield.Configuration(
    host = "http://localhost:8000"
)

# The client must configure the authentication and authorization parameters
# in accordance with the API server security policy.
# Examples for each auth method are provided below, use the example that
# satisfies your auth use case.

# Configure API key authorization: apiKey
configuration.api_key['apiKey'] = os.environ["API_KEY"]

# Uncomment below to setup prefix (e.g. Bearer) for API key, if needed
# configuration.api_key_prefix['apiKey'] = 'Bearer'

configuration.access_token = os.environ["ACCESS_TOKEN"]

# Enter a context with an instance of the API client
with lanefield.ApiClient(configuration) as api_client:
    # Create an instance of the API class
    api_instance = lanefield.WebhooksApi(api_client)
    id = 'id_example' # str | 

    try:
        # Send an event to all endpoints again (after fixing a receiver)
        api_instance.redeliver_event(id)
    except Exception as e:
        print("Exception when calling WebhooksApi->redeliver_event: %s\n" % e)
```



### Parameters


Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **str**|  | 

### Return type

void (empty response body)

### Authorization

[apiKey](../README.md#apiKey), [oauth2](../README.md#oauth2)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/problem+json

### HTTP response details

| Status code | Description | Response headers |
|-------------|-------------|------------------|
**202** | Queued |  -  |
**400** | Error |  -  |
**401** | Error |  -  |
**404** | Error |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

