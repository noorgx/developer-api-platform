# Address


## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**name** | **str** | no control characters, not only spaces | 
**line1** | **str** | no control characters, not only spaces | 
**city** | **str** | no control characters, not only spaces | 
**postal_code** | **str** | no control characters, not only spaces | 
**country** | **str** | ISO 3166-1 alpha-2 | 

## Example

```python
from lanefield.models.address import Address

# TODO update the JSON string below
json = "{}"
# create an instance of Address from a JSON string
address_instance = Address.from_json(json)
# print the JSON string representation of the object
print(Address.to_json())

# convert the object into a dict
address_dict = address_instance.to_dict()
# create an instance of Address from a dict
address_from_dict = Address.from_dict(address_dict)
```
[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)


