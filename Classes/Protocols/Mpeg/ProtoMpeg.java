package FMG.Panda.Protocols.Mpeg;

import FMG.Panda.*;
import ants.*;

public class ProtoMpeg extends PandaProtocol {

	public static int applicationIPPort = 8800;

	// Define default constructor
	public ProtoMpeg() throws Exception {
		// Always need to call these two functions before calling
		// addCapsule()
		startProtocolDefn();
		startGroupDefn();

		// Use addCapsule() to tell ANTS what Capsules you will
		// be using in your protocol
		addCapsule("FMG.Panda.PandaDataCapsule");
		addCapsule("FMG.Panda.PandaAdaptorCapsule");
		addCapsule("FMG.Panda.Protocols.Mpeg.ProtoMpegDataCapsule");
		addCapsule("FMG.Panda.Protocols.Mpeg.AdaptorCapsule0");
		addCapsule("FMG.Panda.Protocols.Mpeg.AdaptorCapsule1");
		addCapsule("FMG.Panda.Protocols.Mpeg.AdaptorCapsule2");
		
		// Always need to call these two functions after calling
		// addCapsule()
		endGroupDefn();
		endProtocolDefn();
	}

	protected String[] getCapsuleNames() {
		String cNames[] = {
			"FMG.Panda.Protocols.Mpeg.ProtoMpegDataCapsule",
			"FMG.Panda.Protocols.Mpeg.AdaptorCapsule0",
			"FMG.Panda.Protocols.Mpeg.AdaptorCapsule1",
			"FMG.Panda.Protocols.Mpeg.AdaptorCapsule2"
		};
		return cNames;
	}
	
	// This required function returns the port number of the application 
	protected int getAppIPPort_ProtoDep() {
		return applicationIPPort;
	}

	protected int getAppIPPort_ProtoDep(PandaDataCapsule cap) {
		return cap.srcIPPort;
	}

	protected int getAppReqIPPort_ProtoDep() {
		return applicationIPPort;
	}
}
