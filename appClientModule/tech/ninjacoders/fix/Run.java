package tech.ninjacoders.fix;

import java.io.IOException;
import java.util.Properties;

import javax.jms.Connection;
import javax.jms.ConnectionFactory;
import javax.jms.JMSException;
import javax.jms.MessageProducer;
import javax.jms.Queue;
import javax.jms.Session;
import javax.jms.Topic;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import quickfix.ConfigError;
import quickfix.RuntimeError;


public class Run {
	
	
//	private static Context createInitialContext() throws NamingException {
//		
//		
//		Properties jndiProperties = new Properties();
//		jndiProperties.put(Context.INITIAL_CONTEXT_FACTORY, "org.wildfly.naming.client.WildFlyInitialContextFactory"); 
//		jndiProperties.put(Context.PROVIDER_URL, "http-remoting://10.242.4.201:8080"); 
//		jndiProperties.put(Context.SECURITY_PRINCIPAL, "ashtar");
//		jndiProperties.put(Context.SECURITY_CREDENTIALS, "bovespa123$");
//		return new InitialContext(jndiProperties);
//	}
	
	
//	private static Context createProtonContext() throws NamingException {
//		
//		Properties jndiProperties = new Properties();
//		jndiProperties.put(Context.INITIAL_CONTEXT_FACTORY, "org.wildfly.naming.client.WildFlyInitialContextFactory"); 
//		jndiProperties.put(Context.PROVIDER_URL, "http-remoting://10.230.1.21:8080");
//		jndiProperties.put(Context.SECURITY_PRINCIPAL, "ashtar");
//		jndiProperties.put(Context.SECURITY_CREDENTIALS, "bovespa123$");
//		return new InitialContext(jndiProperties);
//		
//	}

	
	public static void main(String[] args) throws NamingException, InterruptedException, JMSException, IOException {
		
		
		 
		 

		 
		//Fix fix = new Fix(args[0], ")6$Rk;e*uZZ%"); //01 derivs
		Fix fix = new Fix(args[0], "6.3{NZagF(f0"); //02 derivs
		
		
		//Fix fix = new Fix("fix_prod_ch2.cfg");
		
		//TradesSubscriber subscriber = new TradesSubscriber(producer, session);
		
		TradesSubscriber subscriber = new TradesSubscriber();
		
		
		
		//subscriber.setProtonParameters(producerProton, sessionProton);
		
		
		
		JPCentral jpCentral = new JPCentral();
		
		fix.setSubscriber(subscriber);
		fix.setSubscriber(jpCentral);
		
		
		try {
			
			Fix.start();
			
		} catch (RuntimeError e) {
			
			e.printStackTrace(); 
			
		} catch (ConfigError e) {
			
			e.printStackTrace();
			
		}
		
		
		subscriber.startConsumer();
		
	

	}

}
