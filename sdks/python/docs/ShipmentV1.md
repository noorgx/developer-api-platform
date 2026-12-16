# ShipmentV1


## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**id** | **str** |  | 
**reference** | **str** |  | 
**status** | **str** | v1 folds picked_up and out_for_delivery into in_transit | 
**weight_grams** | **int** |  | 
**created_at** | **datetime** |  | 

## Example

```python
from lanefield.models.shipment_v1 import ShipmentV1

# TODO update the JSON string below
json = "{}"
# create an instance of ShipmentV1 from a JSON string
shipment_v1_instance = ShipmentV1.from_json(json)
# print the JSON string representation of the object
print(ShipmentV1.to_json())

# convert the object into a dict
shipment_v1_dict = shipment_v1_instance.to_dict()
# create an instance of ShipmentV1 from a dict
shipment_v1_from_dict = ShipmentV1.from_dict(shipment_v1_dict)
```
[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)


