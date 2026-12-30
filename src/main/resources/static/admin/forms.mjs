export const models = {
  "RoomForm": {
    "type": "object",
    "properties": {
      "propertyId": {
        "type": "integer",
        "format": "int64",
        "exclusiveMinimum": 0
      },
      "name": {
        "type": "string",
        "minLength": 1
      },
      "roomCode": {
        "type": "string",
        "minLength": 1
      },
      "slug": {
        "type": "string",
        "minLength": 1,
        "pattern": "[a-z0-9-]*[a-z-][a-z0-9-]*"
      },
      "description": {
        "type": "string"
      },
      "maxGuests": {
        "type": "integer",
        "format": "int32",
        "exclusiveMinimum": 0
      },
      "area": {
        "type": "number",
        "exclusiveMinimum": 0
      },
      "bedCount": {
        "type": "integer",
        "format": "int32",
        "exclusiveMinimum": 0
      },
      "bedType": {
        "type": "string"
      },
      "policies": {
        "type": "string"
      },
      "priceDaily": {
        "type": "number",
        "exclusiveMinimum": 0
      },
      "price3Hours": {
        "type": "number",
        "exclusiveMinimum": 0
      },
      "priceExtraHour": {
        "type": "number",
        "exclusiveMinimum": 0
      },
      "weekendPrice": {
        "type": "number",
        "exclusiveMinimum": 0
      },
      "allowDaily": {
        "type": "boolean"
      },
      "allow3Hours": {
        "type": "boolean"
      },
      "isFeatured": {
        "type": "boolean"
      },
      "cleaningMinutes": {
        "type": "integer",
        "format": "int32",
        "maximum": 1440,
        "minimum": 0
      },
      "status": {
        "type": "string",
        "pattern": "ACTIVE|INACTIVE|MAINTENANCE"
      }
    },
    "required": [
      "name",
      "roomCode",
      "slug"
    ]
  },
  "PropertyForm": {
    "type": "object",
    "properties": {
      "branchId": {
        "type": "integer",
        "format": "int64",
        "exclusiveMinimum": 0
      },
      "name": {
        "type": "string",
        "minLength": 1
      },
      "slug": {
        "type": "string",
        "minLength": 1,
        "pattern": "[a-z0-9-]+"
      },
      "address": {
        "type": "string"
      },
      "description": {
        "type": "string"
      },
      "latitude": {
        "type": "number",
        "maximum": 90,
        "minimum": -90
      },
      "longitude": {
        "type": "number",
        "maximum": 180,
        "minimum": -180
      },
      "dailyCheckIn": {
        "type": "string",
        "format": "time-local"
      },
      "dailyCheckOut": {
        "type": "string",
        "format": "time-local"
      },
      "policies": {
        "type": "string"
      },
      "cancelHours": {
        "type": "integer",
        "format": "int32",
        "minimum": 0
      },
      "isFeatured": {
        "type": "boolean"
      },
      "status": {
        "type": "string",
        "pattern": "ACTIVE|INACTIVE"
      }
    },
    "required": [
      "name",
      "slug"
    ]
  },
  "Profile": {
    "type": "object",
    "properties": {
      "fullName": {
        "type": "string",
        "maxLength": 120,
        "minLength": 0
      },
      "phone": {
        "type": "string",
        "pattern": "[+0-9 -]{8,18}"
      }
    },
    "required": [
      "fullName"
    ]
  },
  "Feedback": {
    "type": "object",
    "properties": {
      "bookingId": {
        "type": "integer",
        "format": "int64",
        "exclusiveMinimum": 0
      },
      "rating": {
        "type": "integer",
        "format": "int32",
        "maximum": 5,
        "minimum": 1
      },
      "comment": {
        "type": "string",
        "maxLength": 3000,
        "minLength": 0
      }
    }
  },
  "TranslationForm": {
    "type": "object",
    "properties": {
      "entityType": {
        "type": "string",
        "minLength": 1
      },
      "entityId": {
        "type": "integer",
        "format": "int64",
        "exclusiveMinimum": 0
      },
      "fieldName": {
        "type": "string",
        "minLength": 1
      },
      "languageCode": {
        "type": "string",
        "minLength": 1,
        "pattern": "[a-z]{2,3}"
      },
      "translatedValue": {
        "type": "string",
        "minLength": 1
      }
    },
    "required": [
      "entityType",
      "fieldName",
      "languageCode",
      "translatedValue"
    ]
  },
  "PriceForm": {
    "type": "object",
    "properties": {
      "roomId": {
        "type": "integer",
        "format": "int64",
        "exclusiveMinimum": 0
      },
      "name": {
        "type": "string",
        "minLength": 1
      },
      "startDate": {
        "type": "string",
        "format": "date"
      },
      "endDate": {
        "type": "string",
        "format": "date"
      },
      "bookingStartDate": {
        "type": "string",
        "format": "date"
      },
      "bookingEndDate": {
        "type": "string",
        "format": "date"
      },
      "daysOfWeek": {
        "type": "array",
        "items": {
          "type": "integer",
          "format": "int32",
          "maximum": 7,
          "minimum": 1
        },
        "maxItems": 7,
        "minItems": 1
      },
      "priceDaily": {
        "type": "number",
        "exclusiveMinimum": 0
      },
      "price3Hours": {
        "type": "number",
        "exclusiveMinimum": 0
      },
      "priceExtraHour": {
        "type": "number",
        "exclusiveMinimum": 0
      },
      "priority": {
        "type": "integer",
        "format": "int32"
      },
      "isActive": {
        "type": "boolean"
      }
    },
    "required": [
      "endDate",
      "name",
      "startDate"
    ]
  },
  "Block": {
    "type": "object",
    "properties": {
      "roomId": {
        "type": "integer",
        "format": "int64",
        "exclusiveMinimum": 0
      },
      "startAt": {
        "type": "string",
        "format": "date-time"
      },
      "endAt": {
        "type": "string",
        "format": "date-time"
      },
      "kind": {
        "type": "string",
        "minLength": 1,
        "pattern": "BLOCKED|CLEANING|MAINTENANCE"
      },
      "reason": {
        "type": "string",
        "maxLength": 500,
        "minLength": 0
      }
    },
    "required": [
      "endAt",
      "kind",
      "reason",
      "startAt"
    ]
  },
  "Note": {
    "type": "object",
    "properties": {
      "reason": {
        "type": "string",
        "maxLength": 2000,
        "minLength": 0
      }
    },
    "required": [
      "reason"
    ]
  },
  "PromoForm": {
    "type": "object",
    "properties": {
      "code": {
        "type": "string",
        "maxLength": 80,
        "minLength": 0
      },
      "startsAt": {
        "type": "string",
        "format": "date-time"
      },
      "endsAt": {
        "type": "string",
        "format": "date-time"
      },
      "discountType": {
        "type": "string",
        "minLength": 1,
        "pattern": "FIXED|PERCENT"
      },
      "discountValue": {
        "type": "number",
        "exclusiveMinimum": 0
      },
      "minAmount": {
        "type": "number",
        "minimum": 0
      },
      "maxDiscount": {
        "type": "number",
        "exclusiveMinimum": 0
      },
      "usageLimit": {
        "type": "integer",
        "format": "int32",
        "exclusiveMinimum": 0
      },
      "userLimit": {
        "type": "integer",
        "format": "int32",
        "exclusiveMinimum": 0
      },
      "roomId": {
        "type": "integer",
        "format": "int64",
        "exclusiveMinimum": 0
      },
      "propertyId": {
        "type": "integer",
        "format": "int64",
        "exclusiveMinimum": 0
      },
      "isActive": {
        "type": "boolean"
      }
    },
    "required": [
      "code",
      "discountType",
      "discountValue",
      "endsAt",
      "startsAt"
    ]
  },
  "FeeForm": {
    "type": "object",
    "properties": {
      "name": {
        "type": "string",
        "minLength": 1
      },
      "description": {
        "type": "string"
      },
      "roomId": {
        "type": "integer",
        "format": "int64",
        "exclusiveMinimum": 0
      },
      "propertyId": {
        "type": "integer",
        "format": "int64",
        "exclusiveMinimum": 0
      },
      "startDate": {
        "type": "string",
        "format": "date"
      },
      "endDate": {
        "type": "string",
        "format": "date"
      },
      "chargeType": {
        "type": "string",
        "minLength": 1,
        "pattern": "FIXED|PERCENT"
      },
      "chargeUnit": {
        "type": "string",
        "minLength": 1,
        "pattern": "PER_DAY|PER_BOOKING|PER_HOUR|PER_GUEST"
      },
      "rentalType": {
        "type": "string",
        "minLength": 1,
        "pattern": "DAILY|THREE_HOURS|ALL"
      },
      "amount": {
        "type": "number",
        "exclusiveMinimum": 0
      },
      "isActive": {
        "type": "boolean"
      }
    },
    "required": [
      "amount",
      "chargeType",
      "chargeUnit",
      "endDate",
      "name",
      "rentalType",
      "startDate"
    ]
  },
  "Reservation": {
    "type": "object",
    "properties": {
      "roomId": {
        "type": "integer",
        "format": "int64",
        "exclusiveMinimum": 0
      },
      "rentalType": {
        "type": "string",
        "enum": [
          "DAILY",
          "THREE_HOURS"
        ]
      },
      "checkIn": {
        "type": "string",
        "format": "date-time"
      },
      "checkOut": {
        "type": "string",
        "format": "date-time"
      },
      "guests": {
        "type": "integer",
        "format": "int32",
        "exclusiveMinimum": 0
      },
      "customerName": {
        "type": "string",
        "maxLength": 128,
        "minLength": 0
      },
      "phone": {
        "type": "string",
        "minLength": 1,
        "pattern": "[+0-9 -]{8,18}"
      },
      "email": {
        "type": "string",
        "format": "email",
        "minLength": 1
      },
      "promotionCode": {
        "type": "string",
        "maxLength": 80,
        "minLength": 0
      },
      "note": {
        "type": "string",
        "maxLength": 2000,
        "minLength": 0
      }
    },
    "required": [
      "checkIn",
      "checkOut",
      "customerName",
      "email",
      "phone",
      "rentalType"
    ]
  },
  "AmenityForm": {
    "type": "object",
    "properties": {
      "name": {
        "type": "string",
        "minLength": 1
      },
      "iconUrl": {
        "type": "string"
      },
      "isActive": {
        "type": "boolean"
      }
    },
    "required": [
      "name"
    ]
  },
  "Dates": {
    "type": "object",
    "properties": {
      "checkIn": {
        "type": "string",
        "format": "date-time"
      },
      "checkOut": {
        "type": "string",
        "format": "date-time"
      }
    },
    "required": [
      "checkIn",
      "checkOut"
    ]
  },
  "Image": {
    "type": "object",
    "properties": {
      "mediaId": {
        "type": "integer",
        "format": "int64",
        "exclusiveMinimum": 0
      }
    }
  },
  "Refund": {
    "type": "object",
    "properties": {
      "amount": {
        "type": "number",
        "exclusiveMinimum": 0
      },
      "reason": {
        "type": "string",
        "maxLength": 500,
        "minLength": 0
      }
    },
    "required": [
      "amount",
      "reason"
    ]
  },
  "Extend": {
    "type": "object",
    "properties": {
      "checkOut": {
        "type": "string",
        "format": "date-time"
      }
    },
    "required": [
      "checkOut"
    ]
  },
  "Transfer": {
    "type": "object",
    "properties": {
      "roomId": {
        "type": "integer",
        "format": "int64",
        "exclusiveMinimum": 0
      }
    }
  }
}