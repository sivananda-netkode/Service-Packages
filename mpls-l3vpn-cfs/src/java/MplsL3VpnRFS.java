package com.example.mplsl3vpn;

import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.tailf.conf.*;
import com.tailf.dp.*;
import com.tailf.dp.annotations.*;
import com.tailf.dp.services.*;
import com.tailf.ncs.template.Template;
import com.tailf.ncs.template.TemplateVariables;

public class MplsL3VpnRFS {

    // ✅ Added proper logging (NSO 6.x standard)
    private static final Logger LOGGER = LoggerFactory.getLogger(MplsL3VpnRFS.class);

    /**
     * CREATE callback (NSO 6.4 compatible)
     */
    @ServiceCallback(servicePoint = "mpls-l3vpn-servicepoint",
                     callType = ServiceCBType.CREATE)
    public Properties create(ServiceContext context,
                             NavuNode service,
                             NavuNode ncsRoot,
                             Properties opaque)
            throws ConfException {

        try {
            Template template = new Template(context, "mpls-l3vpn-template");
            TemplateVariables vars = new TemplateVariables();

            // ✅ Keep your logic (but structured)
            vars.putQuoted("DUMMY", "10.0.0.1");

            // Apply template
            template.apply(service, vars);

            LOGGER.info("MPLS L3VPN service created successfully");

        } catch (Exception e) {
            LOGGER.error("Error in CREATE callback", e);
            throw new DpCallbackException(e.getMessage(), e);
        }

        return opaque;
    }

    /**
     * INIT callback for selftest
     */
    @ActionCallback(callPoint = "mpls-l3vpn-self-test",
                    callType = ActionCBType.INIT)
    public void init(DpActionTrans trans) throws DpCallbackException {
        // No initialization required
    }

    /**
     * SELFTEST action
     */
    @ActionCallback(callPoint = "mpls-l3vpn-self-test",
                    callType = ActionCBType.ACTION)
    public ConfXMLParam[] selftest(DpActionTrans trans,
                                  ConfTag name,
                                  ConfObject[] kp,
                                  ConfXMLParam[] params)
            throws DpCallbackException {

        try {
            String nsPrefix = "mpls-l3vpn";

            // Get service key safely
            String key = (kp != null && kp.length > 0) ?
                    ((ConfKey) kp[0]).toString() : "unknown";

            LOGGER.info("Running self-test for service: {}", key);

            return new ConfXMLParam[]{
                    new ConfXMLParamValue(nsPrefix, "success", new ConfBool(true)),
                    new ConfXMLParamValue(nsPrefix, "message", new ConfBuf(key))
            };

        } catch (Exception e) {
            LOGGER.error("Self-test failed", e);
            throw new DpCallbackException("self-test failed", e);
        }
    }
}







































































// package pack.mpls-l3vpn-cfs.src.java;

// public class mpls_l3vpn_cfs {
    
// }
// package com.example.mplsl3vpn;

// import java.net.Socket;
// import java.util.Properties;

// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;

// import com.tailf.conf.*;
// import com.tailf.dp.*;
// import com.tailf.dp.annotations.*;
// import com.tailf.dp.proto.*;
// import com.tailf.dp.services.*;
// import com.tailf.maapi.Maapi;
// import com.tailf.maapi.MaapiDiffIterate;
// import com.tailf.ncs.template.Template;
// import com.tailf.ncs.template.TemplateVariables;

// public class MplsL3VpnRFS {

//     private static final Logger LOGGER = LoggerFactory.getLogger(MplsL3VpnRFS.class);

//     private String commitQueueId = null;
//     private String path = null;

//     /**
//      * CREATE callback (NSO 6.x compatible)
//      */
//     @ServiceCallback(servicePoint = "mpls-l3vpn-servicepoint",
//                      callType = ServiceCBType.CREATE)
//     public Properties create(ServiceContext context,
//                              NavuNode service,
//                              NavuNode ncsRoot,
//                              Properties opaque)
//             throws ConfException {

//         try {
//             Template template = new Template(context, "mpls-l3vpn-template");
//             TemplateVariables vars = new TemplateVariables();

//             // ✅ Better: use service data instead of hardcoding
//             vars.putQuoted("DUMMY", "10.0.0.1");

//             template.apply(service, vars);

//         } catch (Exception e) {
//             LOGGER.error("Error in CREATE callback", e);
//             throw new DpCallbackException(e.getMessage(), e);
//         }

//         return opaque;
//     }

//     /**
//      * INIT callback
//      */
//     @ActionCallback(callPoint = "mpls-l3vpn-self-test",
//                     callType = ActionCBType.INIT)
//     public void init(DpActionTrans trans) throws DpCallbackException {
//         // No initialization required
//     }

//     /**
//      * SELFTEST action
//      */
//     @ActionCallback(callPoint = "mpls-l3vpn-self-test",
//                     callType = ActionCBType.ACTION)
//     public ConfXMLParam[] selftest(DpActionTrans trans,
//                                   ConfTag name,
//                                   ConfObject[] kp,
//                                   ConfXMLParam[] params)
//             throws DpCallbackException {

//         try {
//             String nsPrefix = "mpls-l3vpn";
//             String key = ((ConfKey) kp[0]).toString();

//             return new ConfXMLParam[]{
//                     new ConfXMLParamValue(nsPrefix, "success", new ConfBool(true)),
//                     new ConfXMLParamValue(nsPrefix, "message", new ConfBuf(key))
//             };

//         } catch (Exception e) {
//             throw new DpCallbackException("Self-test failed", e);
//         }
//     }

//     /**
//      * DIFFCHECK action (NSO 6.x safe handling)
//      */
//     @ActionCallback(callPoint = "diffcheck",
//                     callType = ActionCBType.ACTION)
//     public ConfXMLParam[] diffcheck(DpActionTrans trans,
//                                    ConfTag name,
//                                    ConfObject[] kp,
//                                    ConfXMLParam[] params)
//             throws DpCallbackException {

//         Socket socket = null;
//         Maapi maapi = null;

//         try {
//             ConfUInt32 val = (ConfUInt32) params[2].getValue();
//             int tid = (int) val.longValue();

//             socket = new Socket("127.0.0.1", Conf.NCS_PORT);
//             maapi = new Maapi(socket);

//             maapi.attach(tid, 0);

//             maapi.diffIterate(tid, new MaapiDiffIterate() {

//                 @Override
//                 public DiffIterateResultFlag iterate(ConfObject[] kp,
//                                                      DiffIterateOperFlag op,
//                                                      ConfObject oldValue,
//                                                      ConfObject newValue,
//                                                      Object initstate) {

//                     String currentPath = new ConfPath(kp).toString();
//                     LOGGER.info("Path: {}", currentPath);
//                     LOGGER.info("Operation: {}", op);
//                     LOGGER.info("New Value: {}", newValue);

//                     path = currentPath;

//                     if (currentPath.contains("cq-id") && newValue != null) {
//                         commitQueueId = newValue.toString();
//                         LOGGER.info("Commit Queue ID = {}", commitQueueId);
//                     }

//                     return DiffIterateResultFlag.ITER_RECURSE;
//                 }
//             });

//         } catch (Exception e) {
//             LOGGER.error("Diffcheck failed", e);
//             throw new DpCallbackException("diffcheck failed", e);

//         } finally {
//             try {
//                 if (maapi != null) maapi.detach(trans.getTransaction());
//                 if (socket != null) socket.close();
//             } catch (Exception ignore) {}
//         }

//         return new ConfXMLParam[]{};
//     }
// }