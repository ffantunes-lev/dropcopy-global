package tech.ninjacoders.fix;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;

import quickfix.ConfigError;
import quickfix.DefaultMessageFactory;
import quickfix.FileLogFactory;
import quickfix.FileStoreFactory;
import quickfix.Initiator;
import quickfix.LogFactory;
import quickfix.MessageFactory;
import quickfix.MessageStoreFactory;
import quickfix.RuntimeError;
import quickfix.SessionID;
import quickfix.SessionSettings;
import quickfix.SocketInitiator;


public class Fix {
	
	private FixApp fixApplication;
	private static Initiator initiator;
	public static SessionID sessionID;
	
	
	public Fix(String filename, String password) throws IOException {
		
		fixApplication = new FixApp(password);
		
		try {
			SessionSettings settings = new SessionSettings(new FileInputStream(filename));
		
		 	//fixApplication.setSessionSettings(settings);
		 
			MessageStoreFactory storeFactory = new FileStoreFactory(settings);  
			
			
			
//			int senderSequenceNumber=1385;
//		    int targetSequenceNumber=46702;
//		  
//		    RandomAccessFile file  = new RandomAccessFile("C:\\drop-copy-lev-ch2-mix\\DropCopyGuide\\store\\FIX.4.4-ABRKD00501-DCPDRV01.seqnums", "rw");
//		    file.seek(0);
//		    file.writeUTF("" + senderSequenceNumber + ':'+ targetSequenceNumber);
//		    file.close();
			
			
			
			LogFactory logFactory = new FileLogFactory(settings);
			
		 	MessageFactory messageFactory = new DefaultMessageFactory();
		 	
		 	initiator = new SocketInitiator(fixApplication,storeFactory, settings, logFactory, messageFactory);
		 	   
		} catch (FileNotFoundException e) {
			
			e.printStackTrace();
		} catch (ConfigError e) {
			
			e.printStackTrace();
		}
 	   
 	  
	}
	
	public static void start() throws RuntimeError, ConfigError
	{
		
		
			initiator.start();
	}
	
	public static void stop() throws RuntimeError, ConfigError{
	
		initiator.stop();
	}
	

	public void setSubscriber(ExecutionsSubscriber s) {
		
		fixApplication.registerSubscriber(s);
	
		
	}
	


}




