package FMG.Panda;

import java.util.*;
import ants.*;

public abstract class PandaProtocol
    extends Protocol
{
    public int getAppIPPort() {
        return getAppIPPort_ProtoDep();
    }

    protected abstract int getAppIPPort_ProtoDep();
}
