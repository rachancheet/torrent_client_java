package org.example;

import java.io.*;


import eu.fraho.libs.beencode.*;
//import org.apache.commons.codec.binary;
import eu.fraho.libs.beencode.BDict;
import org.apache.commons.codec.digest.DigestUtils;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class Main {

    void main() throws IOException {
        InputStream is = new FileInputStream("debian-iso.torrent");
        BDict torbdict = BDict.of(is);
        BDict info = (BDict) torbdict.get("info");
        byte[] infobytes = NodeFactory.encode(torbdict.get("info"));
        byte[] infohash = DigestUtils.sha1(infobytes);

        var peerID = new byte[20];
        Random random = new Random();
        random.nextBytes(peerID);
        int Port = 5454;

        StringBuilder result = new StringBuilder();
        URL baseUrl = new URL(torbdict.get("announce").toString());
        String query =
                "info_hash="  + percentEncode(infohash) +
                        "&peer_id="   + percentEncode(peerID) +
                        "&port="      + Port +
                        "&uploaded=0" +
                        "&downloaded=0" +
                        "&compact=1" +
                        "&left="      + info.get("length");
        URL url = new URL(baseUrl + "?" + query);


        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
//        try (BufferedReader reader = new BufferedReader(
//                new InputStreamReader(conn.getInputStream()))) {
//            for (String line; (line = reader.readLine()) != null; ) {
//                result.append(line);
//            }
//        }
//        IO.println(result.toString());
        var response = BDict.of(conn.getInputStream());
        IO.println(response.toString());
        IO.println(response.keySet());

        var interval_string = Integer.parseInt(response.get("interval").toString());
        IO.println(interval_string);
        IO.println(response.get("peers").getValue());
//        var peers = response.get("peers").getValue();


        byte[] peers = NodeFactory.encode(response.get("peers"));
        int peersize = 6;
        int npeers = peers.length/peersize;
        IO.println(peers.length);
        if(peers.length%peersize!=0){
            IO.println("malformed peers");
            return;
        }
        List<Peer> peerlist = new ArrayList();
//        for(int i =0;i<npeers;i++){
//            peerlist.add(new Peer(Arrays.copyOfRange(peers,i*6,i*6+4),Arrays.copyOfRange(peers,i*6+4,i*6+6)));
//        }


        for (int i = 0; i < npeers; i++) {
            int start = i * peersize;
            byte[] ipBytes = Arrays.copyOfRange(peers, start, start + 4);
            byte[] portBytes = Arrays.copyOfRange(peers, start + 4, start + 6);

            Peer peer = new Peer(ipBytes, portBytes);
            peerlist.add(peer);

            // Print human-readable IP and port
            String ipStr = String.format("%d.%d.%d.%d",
                    ipBytes[0] & 0xFF,
                    ipBytes[1] & 0xFF,
                    ipBytes[2] & 0xFF,
                    ipBytes[3] & 0xFF);

            int port = ((portBytes[0] & 0xFF) << 8) | (portBytes[1] & 0xFF);

            System.out.println("Peer " + (i + 1) + " -> IP: " + ipStr + ", Port: " + port);
        }








    }



    private static String percentEncode(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 3);
        for (byte b : bytes) {
            sb.append(String.format("%%%02X", b & 0xFF));
        }
        return sb.toString();
    }


//        void main() throws IOException {
//            InputStream tor = new FileInputStream("debian-iso.torrent");
//            BDict tordict = BDict.of(tor);
//
//            BDict info = (BDict) tordict.get("info");
//
//// 1️⃣ EXACT equivalent of Go's bencode.Marshal(&buf, *i)
//            byte[] infoBencoded = NodeFactory.encode(info);
//
//// 2️⃣ SHA-1 → RAW 20 BYTES (NOT HEX)
//            byte[] infoHash = DigestUtils.sha1(infoBencoded);
//
//// 3️⃣ peer_id = 20 random bytes
//            byte[] peerID = new byte[20];
//            new SecureRandom().nextBytes(peerID);
//
//// 4️⃣ Percent-encode RAW BYTES
//            String infoHashEnc = percentEncode(infoHash);
//            String peerIdEnc   = percentEncode(peerID);
//
//// 5️⃣ Correct "left" field
//            BigInteger lengthBI = ((BInteger) info.get("length")).getValue();
//            long length = lengthBI.longValue();
//
//// 6️⃣ Build URL
//            String query =
//                    "info_hash=" + infoHashEnc +
//                            "&peer_id=" + peerIdEnc +
//                            "&port=5454" +
//                            "&uploaded=0" +
//                            "&downloaded=0" +
//                            "&compact=1" +
//                            "&left=" + length;
//
//            URL url = new URL(tordict.get("announce").toString() + "?" + query);
//
//// 7️⃣ HTTP request
//            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//            conn.setRequestMethod("GET");
//            conn.setRequestProperty("User-Agent", "JavaTorrent/1.0");
//            conn.setConnectTimeout(10_000);
//            conn.setReadTimeout(10_000);
//
//// 8️⃣ Handle response properly
//            InputStream is = conn.getResponseCode() >= 400
//                    ? conn.getErrorStream()
//                    : conn.getInputStream();
//
//            BufferedReader reader = new BufferedReader(
//                    new InputStreamReader(is, StandardCharsets.ISO_8859_1));
//
//            StringBuilder result = new StringBuilder();
//            for (String line; (line = reader.readLine()) != null; ) {
//                result.append(line);
//            }
//
//            System.out.println(result.toString());
//
//
//        }


//        public void read() throws IOException {
            // If you are entirely sure that the file conains a dictionary
//    try (InputStream is = Files.newInputStream(new File("test.dat").toPath())) {
//        BDict dict = BDict.of(is);
//        IO.print(dict);
//    }

//    // If you are pretty sure that the file will contain a single string.
//    // When the parsing successfully created a node, but it has the wrong type, then this Optional is empty.
//    try (InputStream is = Files.newInputStream(new File("test.dat").toPath())) {
//        Optional<BString> maybeString = NodeFactory.decode(is, BString.class);
//    }
//
//    // If you you don't exactly know which element you will read.
//    try (InputStream is = Files.newInputStream(new File("test.dat").toPath())) {
//        BNode<?> node = NodeFactory.decode(is);
//    }
//        }
//    public String encryptPassword(String password) throws NoSuchAlgorithmException, UnsupportedEncodingException {
//
//        MessageDigest crypt = MessageDigest.getInstance("SHA-1");
//        crypt.reset();
//        crypt.update(password.getBytes("UTF-8"));
//
//        return new BigInteger(1, crypt.digest()).toString(16);
//    }
//
//        void main() throws IOException {
////    var exmpstring = "d8:announce41:http://bttracker.debian.org:6969/announce7:comment35:\"Debian CD from cdimage.debian.org\"13:creation datei1573903810e9:httpseedsl145:https://cdimage.debian.org/cdimage/release/10.2.0//srv/cdbuilder.debian.org/dst/deb-cd/weekly-builds/amd64/iso-cd/debian-10.2.0-amd64-netinst.iso145:https://cdimage.debian.org/cdimage/archive/10.2.0//srv/cdbuilder.debian.org/dst/deb-cd/weekly-builds/amd64/iso-cd/debian-10.2.0-amd64-netinst.isoe4:infod6:lengthi351272960e4:name31:debian-10.2.0-amd64-netinst.iso12:piece lengthi262144e6:pieces26800:�\u001F�\u000F���PS�^�� (binary blob of the hashes of each piece)ee";
//
//            try {
////        var pth = Paths.get("debian-iso.torrent");
//                InputStream tor = new FileInputStream(new File("debian-iso.torrent"));
//                BDict tordict = BDict.of(tor);
//                IO.println(tordict.keySet());
////        IO.println(tordict.get("info"));
//                var infoObj = tordict.get("info");
//
//                if (!(infoObj instanceof BDict)) {
//                    return;
//                }
//
//                BDict info = (BDict)infoObj;
////                IO.println(info.toString());
////                IO.println(encryptPassword(info.toString()));
////                IO.println(DigestUtils.sha1Hex("password"));
//
//               var infobytes = NodeFactory.encode(info);
//               IO.println(infobytes);
//
//
//                var InfoHash = DigestUtils.sha1Hex(infobytes);
//                IO.println(InfoHash);
//                var peerID = new byte[20];
//                Random random = new Random();
//                random.nextBytes(peerID);
//                IO.println(Arrays.toString(peerID));
//                int Port = 5454;
//
//
//
//                StringBuilder result = new StringBuilder();
//                URL baseUrl = new URL(tordict.get("announce").toString());
//                String query =
//                        "info_hash="  +percentEncode(inf) +
//                                "&peer_id="   + URLEncoder.encode(new String(peerID), StandardCharsets.ISO_8859_1) +
//                                "&port="      + Port +
//                                "&uploaded=0" +
//                                "&downloaded=0" +
//                                "&compact=1" +
//                                "&left="      + info.get("length");
//                URL url = new URL(baseUrl + "?" + query);
//
//
//                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//                conn.setRequestMethod("GET");
//                try (BufferedReader reader = new BufferedReader(
//                        new InputStreamReader(conn.getInputStream()))) {
//                    for (String line; (line = reader.readLine()) != null; ) {
//                        result.append(line);
//                    }
//                }
//                IO.println(result.toString());
//
//
//
////        IO.println(info.toString());
////                IO.println(info.keySet());
//
//
//
//
//
//
//
//
//
////        System.out.println("infoObj class = " + infoObj.getClass().getName());
//
//
////        IO.println(tordict.get("comment"));
////        IO.println(tordict.get("info"));
//
//
//            } catch (Exception e) {
//                IO.print(e);
//
//            }
//
//
//
//        }


    }
