
# Common GSRS repositories and branches

**IMPORTANT NOTE**: As we create GSRS 3.3.0 we are changing our workflow. The short version is that we transitioned so that most all of our branches have a) the `master` branch where release-ready code will reside and b) the `development` branch where we will push new feature branches for the upcoming version.  Currently several modules still use name `starter` as the default branch.  In the near future those will also be changed to `master`.

For 3.2.0, people just wanting to install and run GSRS should use the [gsrs3-main-deployment](https://github.com/ncats/gsrs3-main-deployment). When you run the services in the deployment, the Maven program will automatically download dependencies from Maven Central.   

For Prerelease 3.3.0, please clone or pull module dependencies from the Github `development` branch. 

If you want code that corresponds to a specific version, use a TAG to accomplish that. For example, clone the default branch but then do:

```
# In this case the default branch is master
git clone --branch master https://github.com/ncats/gsrs-spring-starter
cd gsrs-spring-starter
git fetch --tags
git checkout GSRSv3.2.0PUB
# And then, make a feature branch
git checkout -b my_feature 
```

If you were using a branch whose name has changed on your local machine, you should run some commands to adjust. For example in the repository, GSRSFrontend, `development_3.0` is now `master`. So run these commands **once** locally in the root folder of your cloned GSRSFrontend repository.    

```
git branch -m development_3.0 master
git fetch origin
git branch -u origin/master master
git remote set-head origin -a
```

If you want the latest code that developers are using to make the upcoming version, then the current procedure is to pull/clone from the `development` branch.

Here is a list of common repositories with the default and development branch names.

| Repository | Default branch | Test/Latest branch | Read access | Layer | Type |
|---|---|---|---|---|---|
| [GSRSFrontend](https://github.com/ncats/GSRSFrontend) | `master` | `development` | public | frontend | Angular |
| [gsrs3-main-deployment](https://github.com/ncats/gsrs3-main-deployment) | `main` | not applicable | public | backend | deployment |
| [gsrs-ci](https://github.com/ncats/gsrs-ci) | `master` | `development` | internal | backend | deployment |
| [gsrs-spring-starter](https://github.com/ncats/gsrs-spring-starter) | `master` | `development` | public | backend | starter module |
| [gsrs-spring-module-substances](https://github.com/ncats/gsrs-spring-module-substances) | `master` | `development` | public | backend | starter module |
| [gsrs-spring-module-adverse-events](https://github.com/ncats/gsrs-spring-module-adverse-events) | `starter` | `development` | public | backend | starter module |
| [gsrs-spring-module-drug-applications](https://github.com/ncats/gsrs-spring-module-drug-applications) | `starter` | `development` | public | backend | starter module |
| [gsrs-spring-module-clinical-trials](https://github.com/ncats/gsrs-spring-module-clinical-trials) | `master` | `development` | public | backend | starter module |
| [gsrs-spring-module-impurities](https://github.com/ncats/gsrs-spring-module-impurities) | `starter` | `development` | public | backend | starter module |
| [gsrs-spring-module-invitro-pharmacology](https://github.com/ncats/gsrs-spring-module-invitro-pharmacology) | `master` | `development` | public | backend | starter module |
| [gsrs-spring-module-drug-products](https://github.com/ncats/gsrs-spring-module-drug-products) | `starter` | `development` | public | backend | starter module |
| [gsrs-spring-module-ssg4](https://github.com/ncats/gsrs-spring-module-ssg4) | `master` | `development` | public | backend | starter module |

These will follow a similar pattern, but in practice, most people should not need to clone and install manually.  Even during development, we take steps to either publish new versions on Maven or include them in an `extraJars` folder read by a `installExtraJars.sh` script.


| Repository | Default branch | Test/Latest branch | Read access | Layer | Type |
|---|---|---|---|---|---|
| [molwitch](https://github.com/ncats/molwitch) | `master` | none yet | public | backend | other |
| [molwitch-cdk](https://github.com/ncats/molwitch-cdk) | `master` | none yet | public | backend | other |
| [ncats-common](https://github.com/ncats/ncats-common) | `master` | none yet | public | backend | other |
| [gsrs-services-common](https://github.com/ncats/gsrs-services-common) | `master` | none yet | public | backend | other |


For **REFERERENCE ONLY**, this table provides an **OLD VERSION** of the list of repositories and  their banch defaults.

| Repository | Default branch | Read access | Layer | Type |
|---|---|---|---|---|
| [GSRSFrontend](https://github.com/ncats/GSRSFrontend) | `development_3.0` | public | frontend | Angular |
| [gsrs3-main-deployment](https://github.com/ncats/gsrs3-main-deployment) | `main` | public | backend | deployment |
| [gsrs-ci](https://github.com/ncats/gsrs-ci) | `fda` | internal | backend | deployment |
| [gsrs-spring-starter](https://github.com/ncats/gsrs-spring-starter) | `master` | public | backend | starter module |
| [gsrs-spring-module-substances](https://github.com/ncats/gsrs-spring-module-substances) | `master` | public | backend | starter module |
| [gsrs-spring-module-adverse-events](https://github.com/ncats/gsrs-spring-module-adverse-events) | `starter` | public | backend | starter module |
| [gsrs-spring-module-drug-applications](https://github.com/ncats/gsrs-spring-module-drug-applications) | `starter` | public | backend | starter module |
| [gsrs-spring-module-clinical-trials](https://github.com/ncats/gsrs-spring-module-clinical-trials) | `master` | public | backend | starter module |
| [gsrs-spring-module-impurities](https://github.com/ncats/gsrs-spring-module-impurities) | `starter` | public | backend | starter module |
| [gsrs-spring-module-invitro-pharmacology](https://github.com/ncats/gsrs-spring-module-invitro-pharmacology) | `master` | public | backend | starter module |
| [gsrs-spring-module-drug-products](https://github.com/ncats/gsrs-spring-module-drug-products) | `starter` | public | backend | starter module |
| [gsrs-spring-module-ssg4](https://github.com/ncats/gsrs-spring-module-ssg4) | `master` | public | backend | starter module |
| [molwitch](https://github.com/ncats/molwitch) | `master` | public | backend | other |
| [molwitch-cdk](https://github.com/ncats/molwitch-cdk) | `master` | public | backend | other |
| [ncats-common](https://github.com/ncats/ncats-common) | `master` | public | backend | other |
| [gsrs-services-common](https://github.com/ncats/gsrs-services-common) | `master` | public | backend | other |
