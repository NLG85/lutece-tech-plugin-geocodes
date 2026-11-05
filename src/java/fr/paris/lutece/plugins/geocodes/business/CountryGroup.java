package fr.paris.lutece.plugins.geocodes.business;

import java.util.List;

public class CountryGroup
{
    private String code;
    private List<Country> countryList;
    private List<CountryChanges> newCountries;
    private int pendingChanges;

    public String getCode()
    {
        return code;
    }

    public void setCode(String code)
    {
        this.code = code;
    }

    public List<Country> getCountryList()
    {
        return countryList;
    }

    public void setCountryList(List<Country> countryList)
    {
        this.countryList = countryList;
    }

    public List<CountryChanges> getNewCountries()
    {
        return newCountries;
    }

    public void setNewCountries(List<CountryChanges> newCountries)
    {
        this.newCountries = newCountries;
    }

    public int getPendingChanges()
    {
        return pendingChanges;
    }

    public void setPendingChanges(int pendingChanges)
    {
        this.pendingChanges = pendingChanges;
    }
}
