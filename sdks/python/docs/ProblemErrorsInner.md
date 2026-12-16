# ProblemErrorsInner


## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**var_field** | **str** |  | [optional] 
**message** | **str** |  | [optional] 

## Example

```python
from lanefield.models.problem_errors_inner import ProblemErrorsInner

# TODO update the JSON string below
json = "{}"
# create an instance of ProblemErrorsInner from a JSON string
problem_errors_inner_instance = ProblemErrorsInner.from_json(json)
# print the JSON string representation of the object
print(ProblemErrorsInner.to_json())

# convert the object into a dict
problem_errors_inner_dict = problem_errors_inner_instance.to_dict()
# create an instance of ProblemErrorsInner from a dict
problem_errors_inner_from_dict = ProblemErrorsInner.from_dict(problem_errors_inner_dict)
```
[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)


