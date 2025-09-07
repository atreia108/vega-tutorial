# Vega Tutorial

This repository contains sample code showing the [Vega framework](https://www.github.com/atreia108/vega) in action. Please see the tutorials on the Vega [wiki](https://github.com/atreia108/vega/wiki) for more information.

The following federate projects are included:

* **Outpost** - The main federate (created with Vega) that creates the lunar rovers and facilitates their movement on the Aitken basin. 
* **MapViewer** - A Swing application that displays the positions of object instances of the type `PhysicalEntity` in the Aitken basin in real-time.
* **Operations** - A "controller" federate of sorts that dispatches cargo pickup missions to lunar rovers that are available.