# EventDeliveries


## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**delivered** | **int** |  | 
**pending** | **int** |  | 
**failed** | **int** |  | 

## Example

```python
from lanefield.models.event_deliveries import EventDeliveries

# TODO update the JSON string below
json = "{}"
# create an instance of EventDeliveries from a JSON string
event_deliveries_instance = EventDeliveries.from_json(json)
# print the JSON string representation of the object
print(EventDeliveries.to_json())

# convert the object into a dict
event_deliveries_dict = event_deliveries_instance.to_dict()
# create an instance of EventDeliveries from a dict
event_deliveries_from_dict = EventDeliveries.from_dict(event_deliveries_dict)
```
[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)


