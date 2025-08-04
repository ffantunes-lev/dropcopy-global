package tech.ninjacoders.fix;

import java.util.ArrayList;

import quickfix.Application;
import quickfix.DoNotSend;
import quickfix.FieldNotFound;
import quickfix.IncorrectTagValue;
import quickfix.Message;
import quickfix.SessionID;
import quickfix.UnsupportedMessageType;
import quickfix.field.RawData;
import quickfix.field.RawDataLength;
import quickfix.fix44.ExecutionReport;
import quickfix.fix44.Logon;
import quickfix.fix44.OrderCancelReject;
import quickfix.MessageCracker;

public class FixApp extends MessageCracker implements Application, ExecutionsPublisher {
	
	private static ArrayList<ExecutionsSubscriber> subscribers = new ArrayList<ExecutionsSubscriber>();

//	private SessionSettings settings;
//
//	public void setSessionSettings(SessionSettings settings) {
//		this.settings = settings;
//	}
	
	
	private String password;
	
	public FixApp(String password) {
		this.password = password;
	}

	@Override
	public void fromAdmin(Message message, SessionID sessionID)  {
			


	}

	@Override
	public void fromApp(Message message, SessionID sessionID) {
			

		try {
			crack(message, sessionID);
		} catch (UnsupportedMessageType e) {
			
			System.err.println("UnsupportedMessage");
			System.err.println(message);
			
		} catch (FieldNotFound e) {
			
			e.printStackTrace();
		} catch (IncorrectTagValue e) {
			
			e.printStackTrace();
		}

	}

	@Override
	public void onCreate(SessionID arg0) {
		

	}

	@Override
	public void onLogon(SessionID arg0) {
		

	}

	@Override
	public void onLogout(SessionID arg0) {
		

	}

	@Override
	public void toAdmin(Message message, SessionID sessionID) {
		
		
		
		if (message instanceof Logon) {
			Logon logon = (Logon) message;
			((Logon) message).set(new RawDataLength(12));

			//logon.set(new RawData(")6$Rk;e*uZZ%")); //01 derivs
			
//			logon.set(new RawData("6.3{NZagF(f0")); //02 derivs
			
			logon.set(new RawData(password)); //02 derivs

		}
		
	}

	@Override
	public void toApp(Message message, SessionID arg1) throws DoNotSend {

	}

	public void onMessage(quickfix.fix44.ExecutionReport executionReport, SessionID sessionID) throws FieldNotFound {

		
		try {
			
			synchronized (this) {
				notifySubscribers(executionReport);
			}
				
		}catch(Exception e) {
			e.printStackTrace();
		}
			
	}

	@Override
	public void notifySubscribers(ExecutionReport executionReport) {
		for (ExecutionsSubscriber s : subscribers)
			s.updateExecution(executionReport);

	}

	@Override
	public void notifySubscribers(OrderCancelReject cancelReject) {
		

	}

	@Override
	public void registerSubscriber(ExecutionsSubscriber s) {
		
		if (!subscribers.contains(s)) {
			subscribers.add(s);
		}

	}

	@Override
	public void removeSubscriber(ExecutionsSubscriber s) {
		if (subscribers.contains(s)) {
			subscribers.remove(s);
		}

	}

}
