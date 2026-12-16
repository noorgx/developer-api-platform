
# ShipmentCreate


## Properties

Name | Type
------------ | -------------
`reference` | string
`origin` | [Address](Address.md)
`destination` | [Address](Address.md)
`weight` | [Weight](Weight.md)

## Example

```typescript
import type { ShipmentCreate } from '@lanefield/freight'

// TODO: Update the object below with actual values
const example = {
  "reference": null,
  "origin": null,
  "destination": null,
  "weight": null,
} satisfies ShipmentCreate

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as ShipmentCreate
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


