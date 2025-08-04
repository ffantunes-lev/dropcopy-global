package vc.com.lev.ejbclient;

import java.util.List;
import java.util.Map;
import java.util.Properties;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import vc.com.lev.ejb.TradeBean;
import vc.com.lev.entity.Trade;
import vc.com.lev.session.ITrade;



public class LevRemoteAgent {
	
	private ITrade bean;
	
	
	public LevRemoteAgent() throws NamingException {
		
		Context context = createInitialContext();

		System.out.println("context " + context);

		String appName = "trades-ear";
		String moduleName = "trades-ejb";
		String distinctName = "";
		String beanName = TradeBean.class.getSimpleName();
		String interfaceName = ITrade.class.getName();
		String name = "ejb:" + appName + "/" + moduleName + "/" + distinctName + "/" + beanName + "!" + interfaceName;
		System.out.println(name);

		bean = (ITrade) context.lookup(name);
		
		System.out.println("LevRemoteAgent connected...");
		
	}
	
	
	private static Context createInitialContext() throws NamingException {
		
		Properties jndiProperties = new Properties();
		jndiProperties.put(Context.INITIAL_CONTEXT_FACTORY, "org.jboss.naming.remote.client.InitialContextFactory");
		jndiProperties.put(Context.URL_PKG_PREFIXES, "org.jboss.ejb.client.naming");
		jndiProperties.put(Context.PROVIDER_URL, "http-remoting://10.30.4.165:8080"); //servidor testes JP
		
		//jndiProperties.put(Context.PROVIDER_URL, "http-remoting://10.30.6.192:8080"); //producao
		
		jndiProperties.put(Context.SECURITY_PRINCIPAL, "ashtar");
		jndiProperties.put(Context.SECURITY_CREDENTIALS, "bovespa123$");
		jndiProperties.put("jboss.naming.client.ejb.context", true);
		return new InitialContext(jndiProperties);
	}
	
	
//	public List<Trade> getTrades() {
//		
//		return bean.getTrades();
//		
//	}
	
	public void addTrade(Trade trade) {
		
		bean.addTrade(trade);
	
	}
	
	public Map<Integer,String> getCorretoras(){
		
		return bean.carregarCorretoras();
		
	}
	

}
