import com.fazecast.jSerialComm.SerialPort;

public class Main {
    public static void main(String[] args) throws Exception {

        SerialPort port = SerialPort.getCommPort("COM5");
        port.setComPortParameters(57600, 8, SerialPort.ONE_STOP_BIT, SerialPort.NO_PARITY);
        port.setComPortTimeouts(SerialPort.TIMEOUT_READ_BLOCKING, 1000, 0);

        if (port.openPort()) {
            System.out.println("com5を開きました。指を置いてください。");
        } else {
            System.out.println("ポートを開けませんでした。");
            return;
        }

        Thread.sleep(2000);

        // ==== GenImg ====
        byte[] cmd1 = {
                (byte) 0xEF, 0x01, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
                0x01, 0x00, 0x03, 0x01, 0x00, 0x05
        };
        port.writeBytes(cmd1, cmd1.length);
        byte[] res1 = new byte[12];
        port.readBytes(res1, res1.length);
        printResponse("[GenImg]", res1);
        if (res1[9] != 0x00) {
            System.out.println("GenImg 失敗。中断します。");
            port.closePort();
            return;
        }

        // ==== Img2Tz バッファ1 ====
        byte[] cmd2 = {
                (byte) 0xEF, 0x01, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
                0x01, 0x00, 0x04, 0x02, 0x01, 0x00, 0x08
        };
        port.writeBytes(cmd2, cmd2.length);
        byte[] res2 = new byte[12];
        port.readBytes(res2, res2.length);
        printResponse("[Img2Tz1]", res2);
        if (res2[9] != 0x00) {
            System.out.println("Img2Tz1 失敗。中断します。");
            port.closePort();
            return;
        }

        // ==== 指2回目 ====
        System.out.println("もう一度同じ指を置いてください...");
        Thread.sleep(2000);

        // ==== GenImg2 ====
        port.writeBytes(cmd1, cmd1.length);
        byte[] res3 = new byte[12];
        port.readBytes(res3, res3.length);
        printResponse("[GenImg2]", res3);
        if (res3[9] != 0x00) {
            System.out.println("GenImg2 失敗。中断します。");
            port.closePort();
            return;
        }

        // ==== Img2Tz バッファ2 ====
        byte[] cmd3 = {
                (byte) 0xEF, 0x01, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
                0x01, 0x00, 0x04, 0x02, 0x02, 0x00, 0x09
        };
        port.writeBytes(cmd3, cmd3.length);
        byte[] res4 = new byte[12];
        port.readBytes(res4, res4.length);
        printResponse("[Img2Tz2]", res4);
        if (res4[9] != 0x00) {
            System.out.println("Img2Tz2 失敗。中断します。");
            port.closePort();
            return;
        }

        // ==== RegModel ====
        byte[] cmd4 = {
                (byte) 0xEF, 0x01, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
                0x01, 0x00, 0x03, 0x05, 0x00, 0x09
        };
        port.writeBytes(cmd4, cmd4.length);
        byte[] res5 = new byte[12];
        port.readBytes(res5, res5.length);
        printResponse("[RegModel]", res5);
        if (res5[9] != 0x00) {
            System.out.println("RegModel（テンプレート作成）に失敗しました。指が一致しなかった可能性があります。");
            port.closePort();
            return;
        }

        // ==== Store（インデックス 0 に保存）====
        byte[] cmd5 = {
                (byte) 0xEF,
                0x01,
                (byte) 0xFF,
                (byte) 0xFF,
                (byte) 0xFF,
                (byte) 0xFF,
                0x01,
                0x00,
                0x06,
                0x06,
                0x01,
                0x00, 0x06,
                0x00, 0x14
        };
        port.writeBytes(cmd5, cmd5.length);
        byte[] res6 = new byte[12];
        port.readBytes(res6, res6.length);
        printResponse("[Store]", res6);
        if (res6[9] != 0x00) {
            System.out.println("Store 失敗。保存できませんでした。");
            port.closePort();
            return;
        }

        System.out.println("✅ 指紋登録が完了しました（インデックス 0）");

        port.closePort();
    }

    private static void printResponse(String label, byte[] response) {
        StringBuilder sb = new StringBuilder();
        for (byte b : response) {
            sb.append(String.format("%02X ", b));
        }
        System.out.println(label + " 応答: " + sb.toString().trim());
    }
}
