# lanefield.V1Api

All URIs are relative to *http://localhost:8000*

Method | HTTP request | Description
------------- | ------------- | -------------
[**get_shipment_v1**](V1Api.md#get_shipment_v1) | **GET** /v1/shipments/{id} | Get a shipment (v1, weight in grams)


# **get_shipment_v1**
> ShipmentV1 get_shipment_v1(id)

Get a shipment (v1, weight in grams)

### Example

* Api Key Authentication (apiKey):
* OAuth Authentication (oauth2):

```python
import lanefield
from lanefield.models.shipment_v1 import ShipmentV1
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
    api_instance = lanefield.V1Api(api_client)
    id = 'id_example' # str | 

    try:
        # Get a shipment (v1, weight in grams)
        api_response = api_instance.get_shipment_v1(id)
        print("The response of V1Api->get_shipment_v1:\n")
        pprint(api_response)
    except Exception as e:
        print("Exception when calling V1Api->get_shipment_v1: %s\n" % e)
```



### Parameters


Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **str**|  | 

### Return type

[**ShipmentV1**](ShipmentV1.md)

### Authorization

[apiKey](../README.md#apiKey), [oauth2](../README.md#oauth2)

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json, application/problem+json

### HTTP response details

| Status code | Description | Response headers |
|-------------|-------------|------------------|
**200** | The shipment in the v1 shape |  * Deprecation - true <br>  * Sunset - HTTP date after which v1 is removed <br>  |
**400** | Error |  -  |
**401** | Error |  -  |
**404** | Error |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

