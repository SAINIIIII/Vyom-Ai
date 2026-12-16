import com.vyom.assistant.Commands;
public class CommandTest {
 public static void main(String[] args){String[][] cases={{"Jarvis lock phone","LOCK"},{"phone unlock karo","UNLOCK"},{"टॉर्च बंद करो","TORCH_OFF"},{"volume badhao","VOL_UP"},{"आवाज कम करो","VOL_DOWN"},{"battery kitni hai","BATTERY"},{"समय क्या है","TIME"},{"open whatsapp","APP"},{"वाई फाई खोलो","SETTINGS"},{"stop listening","STOP"},{"vyom","WAKE"},{"random words","UNKNOWN"},{"open spotify","APP"},{"open telegram","APP"},{"airplane mode","SETTINGS"},{"sound settings","SETTINGS"},{"storage settings","SETTINGS"},{"play store","APP"}};for(String[] c:cases){String v=Commands.parse(c[0]).type();if(!v.equals(c[1]))throw new AssertionError(c[0]+": "+v);}System.out.println("18 command parser tests passed");}
}
