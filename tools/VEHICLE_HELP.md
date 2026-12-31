# Vehicle chat guide

VehicleHelpClient prints a private chat guide only on the first entry each time a new individual vehicle is encountered by the player; this applies when the local player mounts an M4ShermanEntity-derived vehicle (all current tanks and Flak 88) or PolishWz37Entity. History is stored per player UUID and vehicle UUID in the client config directory, surviving dismounts, deaths, reconnects and game restarts on that installation. It does not pollute other players' chat. /vehiclehelp repeats the guide while mounted; it requires no operator permissions.

Key labels are resolved from registered KeyMappings, including unbound keys. The commander hatch intentionally says Space because its existing handler uses the physical Space key. Ammo comes from the actual standard-ammunition getter and HE caliber registry, with explicit additional weapons for Char B1 and Panther G. Legacy tanks that still consume fire charges are reported honestly. No ammunition behavior was changed.

Flak 88 omits tank movement/hatch controls; Wz.37 reports deploy, packed movement, carried ammo and pickup. Automatic main guns say hold to fire. Char B1 lists both calibers; Panther lists both MG controls and 7.92 mm ammunition.
