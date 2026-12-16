
# EventDeliveries


## Properties

Name | Type
------------ | -------------
`delivered` | number
`pending` | number
`failed` | number

## Example

```typescript
import type { EventDeliveries } from '@lanefield/freight'

// TODO: Update the object below with actual values
const example = {
  "delivered": null,
  "pending": null,
  "failed": null,
} satisfies EventDeliveries

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as EventDeliveries
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


