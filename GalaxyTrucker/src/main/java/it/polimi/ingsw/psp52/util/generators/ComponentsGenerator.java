package it.polimi.ingsw.psp52.util.generators;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.PlayerColor;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.CrewType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;

public final class ComponentsGenerator {
    private static final Connector singleConnector = new Connector(ConnectorType.SINGLE);
    private static final Connector doubleConnector = new Connector(ConnectorType.DOUBLE);
    private static final Connector universalConnector = new Connector(ConnectorType.UNIVERSAL);

    private static final EnumMap<PlayerColor, Cabin> centralCabins = new EnumMap<>(PlayerColor.class);
    static {
        centralCabins.put(PlayerColor.BLUE, new Cabin("tiles/GT-new_tiles_16_for web33.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.DOWN, universalConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, universalConnector);
                }},
                "Central",
                2
        ));
        centralCabins.put(PlayerColor.GREEN, new Cabin("tiles/GT-new_tiles_16_for web34.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.DOWN, universalConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, universalConnector);
                }},
                "Central",
                2
        ));
        centralCabins.put(PlayerColor.RED, new Cabin("tiles/GT-new_tiles_16_for web52.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.DOWN, universalConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, universalConnector);
                }},
                "Central",
                2
        ));
        centralCabins.put(PlayerColor.YELLOW, new Cabin("tiles/GT-new_tiles_16_for web61.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.DOWN, universalConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, universalConnector);
                }},
                "Central",
                2
        ));
    }

    private static final List<Component> components = new ArrayList<>(152);
    static {

        // Battery units
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                2
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web2.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                2
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web3.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.DOWN, singleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                2
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web4.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                2
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web5.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.LEFT, singleConnector);
                }},
                2
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web6.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                2
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web7.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                2
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web8.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                }},
                2
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web9.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                }},
                2
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web10.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, universalConnector);
                }},
                2
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web11.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.LEFT, universalConnector);
                }},
                2
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web12.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.DOWN, doubleConnector);
                }},
                3
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web13.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                3
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web14.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                }},
                3
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web15.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                3
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web16.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.DOWN, singleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                3
        ));
        components.add(new BatteryUnit("tiles/GT-new_tiles_16_for web17.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, singleConnector);
                }},
                3
        ));

        // Standard Cargo holds
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web18.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.DOWN, universalConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web19.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.DOWN, universalConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web20.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, universalConnector);
                }},
                "Standard",
                2
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web21.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                }},
                "Standard",
                2
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web22.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                }},
                "Standard",
                2
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web23.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web24.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web25.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web26.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.LEFT, universalConnector);
                }},
                "Standard",
                2
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web27.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, singleConnector);
                }},
                "Standard",
                3
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web28.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.DOWN, singleConnector);
                }},
                "Standard",
                3
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web29.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, doubleConnector);
                }},
                "Standard",
                3
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web30.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.DOWN, doubleConnector);
                }},
                "Standard",
                3
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web31.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, singleConnector);
                }},
                "Standard",
                3
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web32.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, doubleConnector);
                }},
                "Standard",
                3
        ));

        // Cabins
        components.add(new Cabin("tiles/GT-new_tiles_16_for web35.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, universalConnector);
                    put(Direction.LEFT, singleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web36.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web37.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web38.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.LEFT, singleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web39.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web40.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web41.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, universalConnector);
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web42.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web43.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web44.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.LEFT, doubleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web45.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web46.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web47.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web48.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, universalConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web49.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, universalConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web50.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, universalConnector);
                }},
                "Standard",
                2
        ));
        components.add(new Cabin("tiles/GT-new_tiles_16_for web51.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                "Standard",
                2
        ));

        // Sewer Pipes
        components.add(new SewerPipes("tiles/GT-new_tiles_16_for web53.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, universalConnector);
                }}
        ));
        components.add(new SewerPipes("tiles/GT-new_tiles_16_for web54.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, universalConnector);
                }}
        ));
        components.add(new SewerPipes("tiles/GT-new_tiles_16_for web55.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, universalConnector);
                }}
        ));
        components.add(new SewerPipes("tiles/GT-new_tiles_16_for web56.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, universalConnector);
                }}
        ));
        components.add(new SewerPipes("tiles/GT-new_tiles_16_for web57.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, universalConnector);
                }}
        ));
        components.add(new SewerPipes("tiles/GT-new_tiles_16_for web58.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, singleConnector);
                }}
        ));
        components.add(new SewerPipes("tiles/GT-new_tiles_16_for web59.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, doubleConnector);
                }}
        ));
        components.add(new SewerPipes("tiles/GT-new_tiles_16_for web60.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, doubleConnector);
                }}
        ));

        // Special Cargo holds
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web62.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                "Special",
                1
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web63.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, universalConnector);
                }},
                "Special",
                1
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web64.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                "Special",
                1
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web65.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                "Special",
                1
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web66.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                "Special",
                1
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web67.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.LEFT, universalConnector);
                }},
                "Special",
                1
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web68.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, singleConnector);
                }},
                "Special",
                2
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web69.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                "Special",
                2
        ));
        components.add(new CargoHold("tiles/GT-new_tiles_16_for web70.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, doubleConnector);
                }},
                "Special",
                2
        ));

        // Engines
        components.add(new Engine("tiles/GT-new_tiles_16_for web71.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.RIGHT, universalConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web72.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.RIGHT, universalConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web73.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web74.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web75.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web76.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web77.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web78.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.RIGHT, universalConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web79.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web80.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, universalConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web81.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web82.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.LEFT, singleConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web83.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web84.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web85.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web86.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.LEFT, doubleConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web87.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web88.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web89.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web90.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web91.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.LEFT, universalConnector);
                }},
                1,
                0
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web92.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                }},
                2,
                1
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web93.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.RIGHT, universalConnector);
                }},
                2,
                1
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web94.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                }},
                2,
                1
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web95.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                2,
                1
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web96.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                2,
                1
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web97.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                2,
                1
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web98.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, universalConnector);
                    put(Direction.LEFT, doubleConnector);
                }},
                2,
                1
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web99.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, universalConnector);
                }},
                2,
                1
        ));
        components.add(new Engine("tiles/GT-new_tiles_16_for web100.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.LEFT, universalConnector);
                }},
                2,
                1
        ));

        // Cannons
        EnumMap<Direction, Float> oneCannonFirepower = new EnumMap<>(Direction.class) {{
            put(Direction.UP, 1.0f);
            put(Direction.DOWN, 0.5f);
            put(Direction.LEFT, 0.5f);
            put(Direction.RIGHT, 0.5f);
        }};
        EnumMap<Direction, Float> twoCannonFirepower = new EnumMap<>(Direction.class) {{
            put(Direction.UP, 2.0f);
            put(Direction.DOWN, 1.0f);
            put(Direction.LEFT, 1.0f);
            put(Direction.RIGHT, 1.0f);
        }};
        components.add(new Cannon("tiles/GT-new_tiles_16_for web101.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, singleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web102.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, singleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web103.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, doubleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web104.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, doubleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web105.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.RIGHT, singleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web106.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web107.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, universalConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web108.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.RIGHT, doubleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web109.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, singleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web110.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, universalConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web111.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, singleConnector);
                    put(Direction.RIGHT, universalConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web112.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, singleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web113.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, singleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web114.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, universalConnector);
                    put(Direction.LEFT, singleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web115.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web116.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, universalConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web117.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, universalConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web118.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, doubleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web119.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, doubleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web120.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, universalConnector);
                    put(Direction.LEFT, doubleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web121.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web122.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, universalConnector);
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web123.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web124.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, universalConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web125.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                oneCannonFirepower,
                0
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web126.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, singleConnector);
                }},
                twoCannonFirepower,
                1
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web127.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, doubleConnector);
                }},
                twoCannonFirepower,
                1
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web128.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, universalConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                twoCannonFirepower,
                1
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web129.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.RIGHT, universalConnector);
                }},
                twoCannonFirepower,
                1
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web130.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.RIGHT, universalConnector);
                }},
                twoCannonFirepower,
                1
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web131.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                twoCannonFirepower,
                1
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web132.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                twoCannonFirepower,
                1
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web133.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, universalConnector);
                    put(Direction.LEFT, doubleConnector);
                }},
                twoCannonFirepower,
                1
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web134.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                twoCannonFirepower,
                1
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web135.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                }},
                twoCannonFirepower,
                1
        ));
        components.add(new Cannon("tiles/GT-new_tiles_16_for web136.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, universalConnector);
                }},
                twoCannonFirepower,
                1
        ));

        // Life Support Systems
        components.add(new LifeSupportSystem("tiles/GT-new_tiles_16_for web137.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                CrewType.BROWN_ALIEN
        ));
        components.add(new LifeSupportSystem("tiles/GT-new_tiles_16_for web138.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                CrewType.BROWN_ALIEN
        ));
        components.add(new LifeSupportSystem("tiles/GT-new_tiles_16_for web139.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                }},
                CrewType.BROWN_ALIEN
        ));
        components.add(new LifeSupportSystem("tiles/GT-new_tiles_16_for web140.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, universalConnector);
                }},
                CrewType.BROWN_ALIEN
        ));
        components.add(new LifeSupportSystem("tiles/GT-new_tiles_16_for web141.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                CrewType.BROWN_ALIEN
        ));
        components.add(new LifeSupportSystem("tiles/GT-new_tiles_16_for web142.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.LEFT, universalConnector);
                }},
                CrewType.BROWN_ALIEN
        ));
        components.add(new LifeSupportSystem("tiles/GT-new_tiles_16_for web143.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                CrewType.PURPLE_ALIEN
        ));
        components.add(new LifeSupportSystem("tiles/GT-new_tiles_16_for web144.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                CrewType.PURPLE_ALIEN
        ));
        components.add(new LifeSupportSystem("tiles/GT-new_tiles_16_for web145.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                }},
                CrewType.PURPLE_ALIEN
        ));
        components.add(new LifeSupportSystem("tiles/GT-new_tiles_16_for web146.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, universalConnector);
                }},
                CrewType.PURPLE_ALIEN
        ));
        components.add(new LifeSupportSystem("tiles/GT-new_tiles_16_for web147.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                CrewType.PURPLE_ALIEN
        ));
        components.add(new LifeSupportSystem("tiles/GT-new_tiles_16_for web148.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.LEFT, universalConnector);
                }},
                CrewType.PURPLE_ALIEN
        ));

        // Shields
        HashSet<Direction> shieldedDirections = new HashSet<>() {{
            add(Direction.UP);
            add(Direction.RIGHT);
        }};
        components.add(new Shield("tiles/GT-new_tiles_16_for web149.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, universalConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                shieldedDirections,
                1
        ));
        components.add(new Shield("tiles/GT-new_tiles_16_for web150.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, singleConnector);
                }},
                shieldedDirections,
                1
        ));
        components.add(new Shield("tiles/GT-new_tiles_16_for web151.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, doubleConnector);
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, singleConnector);
                    put(Direction.RIGHT, singleConnector);
                }},
                shieldedDirections,
                1
        ));
        components.add(new Shield("tiles/GT-new_tiles_16_for web152.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, universalConnector);
                    put(Direction.LEFT, doubleConnector);
                }},
                shieldedDirections,
                1
        ));
        components.add(new Shield("tiles/GT-new_tiles_16_for web153.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                shieldedDirections,
                1
        ));
        components.add(new Shield("tiles/GT-new_tiles_16_for web154.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.UP, singleConnector);
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, doubleConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                shieldedDirections,
                1
        ));
        components.add(new Shield("tiles/GT-new_tiles_16_for web155.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, singleConnector);
                    put(Direction.LEFT, universalConnector);
                }},
                shieldedDirections,
                1
        ));
        components.add(new Shield("tiles/GT-new_tiles_16_for web156.jpg",
                new EnumMap<>(Direction.class) {{
                    put(Direction.DOWN, doubleConnector);
                    put(Direction.LEFT, universalConnector);
                    put(Direction.RIGHT, doubleConnector);
                }},
                shieldedDirections,
                1
        ));
    }

    private ComponentsGenerator() {

    }

    public synchronized static List<Component> generateComponents() {
        return components.stream().map(Component::copy).toList();
    }

    public synchronized static Component getCentralCabin(PlayerColor playerColor) {
        return centralCabins.get(playerColor).copy();
    }
}

