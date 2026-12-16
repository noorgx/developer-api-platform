
# Shipment


## Properties

Name | Type
------------ | -------------
`id` | string
`object` | string
`reference` | string
`status` | [ShipmentStatus](ShipmentStatus.md)
`origin` | [Address](Address.md)
`destination` | [Address](Address.md)
`weight` | [Weight](Weight.md)
`trackingNumber` | string
`createdAt` | Date
`updatedAt` | Date

## Example

```typescript
import type { Shipment } from '@lanefield/freight'

// TODO: Update the object below with actual values
const example = {
  "id": shp_9kQ2mX7aLp3VzR1c,
  "object": null,
  "reference": null,
  "status": null,
  "origin": null,
  "destination": null,
  "weight": null,
  "trackingNumber": LF123456789GB,
  "createdAt": null,
  "updatedAt": null,
} satisfies Shipment

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as Shipment
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


