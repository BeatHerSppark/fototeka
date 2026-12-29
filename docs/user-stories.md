# User stories

## Accept a recommendation

As a customer with a camera in my cart, I want to see up to three accessories that fit my model, with a discount, so that I can start shooting as soon as the parcel arrives.

```gherkin
Scenario: Recommendations for the camera in the cart
  Given a "Canon PowerShot SD940 IS" in my cart
  When I continue from the cart
  Then I see at most 3 accessories that fit this model and are in stock
  And each one shows its original price, discount and discounted price
  And the display is counted for each recommendation

Scenario: Accepting a recommendation
  Given I see the "NB-4L battery" for 900 MKD with a 15% discount
  When I add it
  Then it is in my cart for 765 MKD, marked as accepted from a recommendation
  And the total is updated at once

Scenario: Removing the camera
  Given I accepted a recommendation
  When I remove the camera from my cart
  Then the accessory stays in the cart at its full price

Scenario: Continuing without extras
  When I choose "Continue without extras"
  Then I go to delivery and my cart is unchanged
```

## Reserve a unique camera

As a customer, I want the camera in my cart to be held for me, so that nobody buys it while I check out.

```gherkin
Scenario: Two customers want the same camera
  Given another customer has the camera in their cart
  When I try to add it
  Then I am told it is no longer available

Scenario: The reservation runs out
  Given a camera has been in my cart for 15 minutes without an order
  Then it leaves my cart and is back in the shop
```

## Pay for an order

As a customer, I want to pay by card or on delivery.

```gherkin
Scenario: Cash on delivery
  When I place an order with cash on delivery
  Then the order is confirmed at once and the payment is pending until delivery

Scenario: Declined card
  Given the bank declined my payment
  When I try again before the reservation runs out
  Then I can pay for the same order
```

## Follow the goals

As the store manager, I want reports on orders per month, publishing time, same-day shipping and recommendations, so that I know whether the store meets its goals.
