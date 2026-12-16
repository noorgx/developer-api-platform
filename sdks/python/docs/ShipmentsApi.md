# lanefield.ShipmentsApi

All URIs are relative to *http://localhost:8000*

Method | HTTP request | Description
------------- | ------------- | -------------
[**cancel_shipment**](ShipmentsApi.md#cancel_shipment) | **POST** /v2/shipments/{id}/cancel | Cancel a shipment that has not been picked up
[**create_shipment**](ShipmentsApi.md#create_shipment) | **POST** /v2/shipments | Create a shipment
[**get_shipment**](ShipmentsApi.md#get_shipment) | **GET** /v2/shipments/{id} | Get a shipment
[**list_shipments**](ShipmentsApi.md#list_shipments) | **GET** /v2/shipments | List shipments, newest first


# **cancel_shipment**
> Shipment cancel_shipment(id, idempotency_key)

Cancel a shipment that has not been picked up

### Example

* Api Key Authentication (apiKey):
* OAuth Authentication (oauth2):

```python
import lanefield
from lanefield.models.shipment import Shipment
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
    api_instance = lanefield.ShipmentsApi(api_client)
    id = 'id_example' # str | 
    idempotency_key = 'idempotency_key_example' # str | A unique key per logical request (UUID). Kept 24 hours.

    try:
        # Cancel a shipment that has not been picked up
        api_response = api_instance.cancel_shipment(id, idempotency_key)
        print("The response of ShipmentsApi->cancel_shipment:\n")
        pprint(api_response)
    except Exception as e:
        print("Exception when calling ShipmentsApi->cancel_shipment: %s\n" % e)
```



### Parameters


Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **str**|  | 
 **idempotency_key** | **str**| A unique key per logical request (UUID). Kept 24 hours. | 

### Return type

[**Shipment**](Shipment.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2](../README.md#oauth2)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json, application/problem+json

### HTTP response details

| Status code | Description | Response headers |
|-------------|-------------|------------------|
**200** | Cancelled |  -  |
**400** | Error |  -  |
**401** | Error |  -  |
**404** | Error |  -  |
**409** | Error |  -  |
**429** | Rate limit reached for the account&#39;s plan |  * Retry-After - Seconds to wait <br>  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **create_shipment**
> Shipment create_shipment(idempotency_key, shipment_create)

Create a shipment

### Example

* Api Key Authentication (apiKey):
* OAuth Authentication (oauth2):

```python
import lanefield
from lanefield.models.shipment import Shipment
from lanefield.models.shipment_create import ShipmentCreate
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
    api_instance = lanefield.ShipmentsApi(api_client)
    idempotency_key = 'idempotency_key_example' # str | A unique key per logical request (UUID). Kept 24 hours.
    shipment_create = lanefield.ShipmentCreate() # ShipmentCreate | 

    try:
        # Create a shipment
        api_response = api_instance.create_shipment(idempotency_key, shipment_create)
        print("The response of ShipmentsApi->create_shipment:\n")
        pprint(api_response)
    except Exception as e:
        print("Exception when calling ShipmentsApi->create_shipment: %s\n" % e)
```



### Parameters


Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **idempotency_key** | **str**| A unique key per logical request (UUID). Kept 24 hours. | 
 **shipment_create** | [**ShipmentCreate**](ShipmentCreate.md)|  | 

### Return type

[**Shipment**](Shipment.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2](../README.md#oauth2)

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json, application/problem+json

### HTTP response details

| Status code | Description | Response headers |
|-------------|-------------|------------------|
**201** | Created |  * RateLimit-Limit -  <br>  * RateLimit-Remaining -  <br>  * RateLimit-Reset -  <br>  |
**200** | Replay of an earlier request with the same Idempotency-Key |  -  |
**400** | Error |  -  |
**401** | Error |  -  |
**409** | Error |  -  |
**422** | Error |  -  |
**429** | Rate limit reached for the account&#39;s plan |  * Retry-After - Seconds to wait <br>  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **get_shipment**
> Shipment get_shipment(id)

Get a shipment

### Example

* Api Key Authentication (apiKey):
* OAuth Authentication (oauth2):

```python
import lanefield
from lanefield.models.shipment import Shipment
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
    api_instance = lanefield.ShipmentsApi(api_client)
    id = 'id_example' # str | 

    try:
        # Get a shipment
        api_response = api_instance.get_shipment(id)
        print("The response of ShipmentsApi->get_shipment:\n")
        pprint(api_response)
    except Exception as e:
        print("Exception when calling ShipmentsApi->get_shipment: %s\n" % e)
```



### Parameters


Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **str**|  | 

### Return type

[**Shipment**](Shipment.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2](../README.md#oauth2)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json, application/problem+json

### HTTP response details

| Status code | Description | Response headers |
|-------------|-------------|------------------|
**200** | The shipment |  -  |
**400** | Error |  -  |
**401** | Error |  -  |
**404** | Error |  -  |
**429** | Rate limit reached for the account&#39;s plan |  * Retry-After - Seconds to wait <br>  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **list_shipments**
> ShipmentPage list_shipments(limit=limit, starting_after=starting_after, status=status)

List shipments, newest first

### Example

* Api Key Authentication (apiKey):
* OAuth Authentication (oauth2):

```python
import lanefield
from lanefield.models.shipment_page import ShipmentPage
from lanefield.models.shipment_status import ShipmentStatus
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
    api_instance = lanefield.ShipmentsApi(api_client)
    limit = 20 # int |  (optional) (default to 20)
    starting_after = 'starting_after_example' # str | Cursor, the id of the last shipment of the previous page (optional)
    status = lanefield.ShipmentStatus() # ShipmentStatus |  (optional)

    try:
        # List shipments, newest first
        api_response = api_instance.list_shipments(limit=limit, starting_after=starting_after, status=status)
        print("The response of ShipmentsApi->list_shipments:\n")
        pprint(api_response)
    except Exception as e:
        print("Exception when calling ShipmentsApi->list_shipments: %s\n" % e)
```



### Parameters


Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **limit** | **int**|  | [optional] [default to 20]
 **starting_after** | **str**| Cursor, the id of the last shipment of the previous page | [optional] 
 **status** | [**ShipmentStatus**](.md)|  | [optional] 

### Return type

[**ShipmentPage**](ShipmentPage.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2](../README.md#oauth2)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json, application/problem+json

### HTTP response details

| Status code | Description | Response headers |
|-------------|-------------|------------------|
**200** | A page of shipments |  -  |
**400** | Error |  -  |
**401** | Error |  -  |
**422** | Error |  -  |
**429** | Rate limit reached for the account&#39;s plan |  * Retry-After - Seconds to wait <br>  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

