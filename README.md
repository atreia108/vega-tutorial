# Vega Tutorial

This repository contains sample code showing the [Vega framework](https://www.github.com/atreia108/vega) in action. Please refer to the tutorials on the project's [wiki](https://github.com/atreia108/vega/wiki) for more information.

The following federate projects are included here:

* **Outpost** - The main federate (created with Vega) that creates the lunar rovers and facilitates their movement in the Aitken basin. 
* **MapViewer** - A Swing application that displays the positions of object instances of the type `PhysicalEntity` in the Aitken basin in real-time. (This is a repurposed version of the `MapViewer` federate from the Car simulator example in the HLA Starter Kit by Pitch Technologies.)
* **Operations** - A "controller" federate that essentially dispatches cargo pickup missions to lunar rovers that are available.