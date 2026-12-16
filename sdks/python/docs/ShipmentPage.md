# ShipmentPage


## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**object** | **str** |  | 
**data** | [**List[Shipment]**](Shipment.md) |  | 
**has_more** | **bool** |  | 

## Example

```python
from lanefield.models.shipment_page import ShipmentPage

# TODO update the JSON string below
json = "{}"
# create an instance of ShipmentPage from a JSON string
shipment_page_instance = ShipmentPage.from_json(json)
# print the JSON string representation of the object
print(ShipmentPage.to_json())

# convert the object into a dict
shipment_page_dict = shipment_page_instance.to_dict()
# create an instance of ShipmentPage from a dict
shipment_page_from_dict = ShipmentPage.from_dict(shipment_page_dict)
```
[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)


