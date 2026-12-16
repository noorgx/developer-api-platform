# ShipmentCreate


## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**reference** | **str** | your order number; no control characters, not only spaces | 
**origin** | [**Address**](Address.md) |  | 
**destination** | [**Address**](Address.md) |  | 
**weight** | [**Weight**](Weight.md) |  | 

## Example

```python
from lanefield.models.shipment_create import ShipmentCreate

# TODO update the JSON string below
json = "{}"
# create an instance of ShipmentCreate from a JSON string
shipment_create_instance = ShipmentCreate.from_json(json)
# print the JSON string representation of the object
print(ShipmentCreate.to_json())

# convert the object into a dict
shipment_create_dict = shipment_create_instance.to_dict()
# create an instance of ShipmentCreate from a dict
shipment_create_from_dict = ShipmentCreate.from_dict(shipment_create_dict)
```
[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)


