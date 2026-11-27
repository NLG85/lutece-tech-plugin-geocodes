package fr.paris.lutece.plugins.geocodes.business;

public class CityChanges extends City
{
    private int _nIdChanges;

    private String _strAuthor;

    private String _strApplied;

    private String _strLinkedCode;

    private String _strComment;

    public int getIdChanges()
    {
        return _nIdChanges;
    }

    public void setIdChanges(int _nIdChanges)
    {
        this._nIdChanges = _nIdChanges;
    }

    public String getAuthor()
    {
        return _strAuthor;
    }

    public void setAuthor(String _strAuthor)
    {
        this._strAuthor = _strAuthor;
    }

    public String getStatus()
    {
        return _strApplied;
    }

    public void setStatus(String _strStatus)
    {
        this._strApplied = _strStatus;
    }

    public String getLinkedCode()
    {
        return _strLinkedCode;
    }

    public void setLinkedCode(String strLinkedCode)
    {
        this._strLinkedCode = strLinkedCode;
    }

    public String getComment()
    {
        return _strComment;
    }

    public void setComment(String strComment)
    {
        this._strComment = strComment;
    }
}
