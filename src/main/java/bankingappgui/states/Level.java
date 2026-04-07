package bankingappgui.states;

public abstract class Level {
    protected int fee; 
    protected String level;
    
    public double getFee(){
        return fee; 
    } 
    
    public String getLevel(){
        return level; 
    }
    
    @Override
    public String toString(){
        return this.level; 
    }
}
