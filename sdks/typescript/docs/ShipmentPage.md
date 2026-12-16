
# ShipmentPage


## Properties

Name | Type
------------ | -------------
`object` | string
`data` | [Array&lt;Shipment&gt;](Shipment.md)
`hasMore` | boolean

## Example

```typescript
import type { ShipmentPage } from '@lanefield/freight'

// TODO: Update the object below with actual values
const example = {
  "object": null,
  "data": null,
  "hasMore": null,
} satisfies ShipmentPage

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as ShipmentPage
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


